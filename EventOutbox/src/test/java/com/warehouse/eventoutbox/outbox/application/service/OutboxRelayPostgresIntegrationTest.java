package com.warehouse.eventoutbox.outbox.application.service;

import static com.warehouse.eventoutbox.outbox.OutboxFixture.pendingEvent;
import static com.warehouse.eventoutbox.outbox.OutboxFixture.retryPolicy;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

import com.warehouse.eventoutbox.integration.model.EventId;
import com.warehouse.eventoutbox.outbox.OutboxPersistenceTestConfiguration;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventRepository;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventSenderServicePort;
import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxEventStatus;
import com.warehouse.eventoutbox.outbox.domain.model.OutboxEvent;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.KafkaOutboxSendFailureClassifier;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.MicrometerOutboxPublicationMetrics;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.PostgresOutboxRelayLock;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = OutboxPersistenceTestConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OutboxRelayPostgresIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRESQL = new PostgreSQLContainer<>("postgres:16-alpine");

    private static final long LOCK_KEY = 42L;

    static {
        POSTGRESQL.start();
    }

    @Autowired
    private OutboxEventRepository repository;

    @Autowired
    private OutboxEventJpaRepository jpaRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void datasource(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL::getPassword);
    }

    @AfterAll
    static void stopDatabase() {
        POSTGRESQL.stop();
    }

    @BeforeEach
    void cleanOutbox() {
        this.jpaRepository.deleteAll();
    }

    @Test
    void shouldPublishEveryEventExactlyOnceWhenTwoRelaysRunConcurrently() throws Exception {
        final Instant occurredAt = Instant.now().minusSeconds(60);
        final List<OutboxEvent> events = IntStream.range(0, 40)
                .mapToObj(index -> pendingEvent("shipment-" + index, occurredAt))
                .toList();
        events.forEach(this.repository::save);
        final Map<EventId, AtomicInteger> sends = new ConcurrentHashMap<>();
        final OutboxEventSenderServicePort slowSender = outboxEvent -> CompletableFuture.runAsync(() -> {
            sends.computeIfAbsent(outboxEvent.getEventId(), eventId -> new AtomicInteger()).incrementAndGet();
            sleep(Duration.ofMillis(20));
        });
        final CountDownLatch start = new CountDownLatch(1);
        final ExecutorService relays = Executors.newFixedThreadPool(2);
        try {
            final Future<?> first = relays.submit(() -> runAfter(start, relay(slowSender, 5)));
            final Future<?> second = relays.submit(() -> runAfter(start, relay(slowSender, 5)));
            start.countDown();
            first.get(30, TimeUnit.SECONDS);
            second.get(30, TimeUnit.SECONDS);
        } finally {
            relays.shutdownNow();
        }

        assertThat(sends).hasSize(events.size());
        assertThat(sends.values()).allSatisfy(count -> assertThat(count.get()).isEqualTo(1));
        assertThat(this.repository.countByStatus(OutboxEventStatus.PUBLISHED)).isEqualTo(events.size());
    }

    @Test
    void shouldReleaseDatabaseTransactionWhileWaitingForBroker() throws Exception {
        this.repository.save(pendingEvent("shipment-1", Instant.now().minusSeconds(60)));
        final CountDownLatch sending = new CountDownLatch(1);
        final CompletableFuture<Void> acknowledgement = new CompletableFuture<>();
        final OutboxEventSenderServicePort waitingSender = outboxEvent -> {
            sending.countDown();
            return acknowledgement;
        };
        final ExecutorService relayThread = Executors.newSingleThreadExecutor();
        try {
            final Future<?> run = relayThread.submit(() -> relay(waitingSender, 10).publishPending());
            assertThat(sending.await(10, TimeUnit.SECONDS)).isTrue();

            final Integer openTransactions = this.jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                     WHERE datname = current_database() AND pid <> pg_backend_pid()
                       AND state IN ('active', 'idle in transaction')
                    """, Integer.class);
            final Boolean lockFree = this.jdbcTemplate.queryForObject(
                    "SELECT pg_try_advisory_lock(?) AND pg_advisory_unlock(?)", Boolean.class, LOCK_KEY, LOCK_KEY);

            acknowledgement.complete(null);
            run.get(10, TimeUnit.SECONDS);
            assertThat(openTransactions).isZero();
            assertThat(lockFree).isTrue();
        } finally {
            relayThread.shutdownNow();
        }
        assertThat(this.repository.countByStatus(OutboxEventStatus.PUBLISHED)).isEqualTo(1);
    }

    private OutboxRelay relay(final OutboxEventSenderServicePort sender, final int batchSize) {
        final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        return new OutboxRelay(
                this.repository,
                new PostgresOutboxRelayLock(this.jdbcTemplate, LOCK_KEY),
                sender,
                deadEvent -> {
                },
                retryPolicy(),
                new KafkaOutboxSendFailureClassifier(),
                new MicrometerOutboxPublicationMetrics(meterRegistry, this.repository, Clock.systemUTC()),
                new TransactionTemplate(this.transactionManager),
                Runnable::run,
                Clock.systemUTC(),
                batchSize,
                Duration.ofSeconds(5));
    }

    private static void runAfter(final CountDownLatch start, final OutboxRelay relay) {
        try {
            start.await();
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            return;
        }
        relay.publishPending();
    }

    private static void sleep(final Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
