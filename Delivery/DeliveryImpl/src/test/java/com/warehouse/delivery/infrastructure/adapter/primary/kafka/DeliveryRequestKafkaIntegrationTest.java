package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import static com.warehouse.delivery.domain.model.DeliveryFixture.DESTINATION;
import static com.warehouse.delivery.domain.model.DeliveryFixture.ORIGIN;
import static com.warehouse.delivery.domain.model.DeliveryFixture.REQUESTED_AT;
import static com.warehouse.delivery.domain.model.DeliveryFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.event.integration.context.TenantIntegrationEventContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.kafka.infrastructure.config.KafkaConfiguration;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationCompletionRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDepartmentsChangeRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDerivationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDestinationChangeRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTopics;
import com.warehouse.delivery.application.listener.DeliveryAuditLogTranslator;
import com.warehouse.delivery.application.listener.DeliveryIntegrationEventTranslator;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.configuration.DeliveryConfiguration;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;
import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity.OutboxEventEntity;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.DirectoryResourceAccessor;

@Testcontainers
@DirtiesContext
@SpringBootTest(classes = DeliveryRequestKafkaIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.application.name=delivery-request-test",
        "spring.jackson.use-jackson2-defaults=true",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.kafka.consumer.auto-offset-reset=earliest",
        "manager.events.topics.provision=true",
        "manager.events.outbox.enabled=true",
        "manager.events.outbox.relay.enabled=true",
        "manager.events.outbox.relay.poll-interval=1s",
        "manager.events.consumer.retry.max-attempts=4",
        "manager.events.consumer.retry.initial-delay=1s",
        "manager.events.consumer.retry.multiplier=1",
        "manager.events.consumer.retry.max-delay=1s"
})
class DeliveryRequestKafkaIntegrationTest {

    private static final Path CHANGELOG_ROOT = Path.of("../../Application/src/main/resources");
    private static final Duration TIMEOUT = Duration.ofSeconds(40);
    private static final TenantId TENANT = new TenantId(1L);
    private static final TenantId OTHER_TENANT = new TenantId(2L);
    private static final DepartmentId OTHER_DEPARTMENT = new DepartmentId(8L);

    @Container
    private static final PostgreSQLContainer<?> POSTGRESQL = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    private static final ConfluentKafkaContainer KAFKA = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.6.1");

    @Autowired
    private IntegrationEventPublisher integrationEventPublisher;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private TenantContext tenantContext;

    @Autowired
    private DeliveryFinder deliveryFinder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void containers(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @BeforeAll
    static void createSchema() throws Exception {
        try (Connection connection = DriverManager.getConnection(POSTGRESQL.getJdbcUrl(), POSTGRESQL.getUsername(),
                POSTGRESQL.getPassword())) {
            new Liquibase("changelog/db.changelog-master.xml", new DirectoryResourceAccessor(CHANGELOG_ROOT),
                    new JdbcConnection(connection)).update(new Contexts(), new LabelExpression());
        }
    }

    @Test
    void shouldCreateDeliveryWithReadModelHistoryAndPublishedEvents() {
        final DeliveryTargetDto shipment = shipment("101");

        request(creation(shipment, 0));

        final DeliverySnapshot delivery = await(shipment, created -> true);
        assertThat(delivery.status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(delivery.origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(delivery.destination().departmentId()).isEqualTo(DESTINATION);
        assertThat(delivery.steps().getFirst().userId()).isEqualTo(USER_ID);
        assertThat(count("deliveries_rd", shipment)).isEqualTo(1);
        await(() -> publishedFor(delivery) >= 1);
    }

    @Test
    void shouldHandleEveryKindOfRequest() {
        final DeliveryTargetDto shipment = shipment("201");
        final DeliveryTargetDto returned = shipment("202");
        final DeliveryTargetDto canceled = shipment("203");
        final DeliveryTargetDto pallet = pallet("PAL-201");
        final DeliveryTargetDto revertedPallet = pallet("PAL-202");

        request(creation(shipment, 0));
        request(new DeliveryDestinationChangeRequestedIntegrationEvent(shipment, OTHER_DEPARTMENT, at(1)));
        await(shipment, delivery -> OTHER_DEPARTMENT.equals(delivery.destination().departmentId()));
        request(new DeliveryDerivationRequestedIntegrationEvent(returned, shipment, DeliveryDerivationType.RETURN,
                ORIGIN, false, at(2)));
        await(returned, delivery -> true);
        request(creation(canceled, 0));
        request(new DeliveryCancellationRequestedIntegrationEvent(canceled, DeliveryCancelReason.SHIPMENT_WITHDRAWN,
                at(3)));
        await(canceled, delivery -> delivery.status() == DeliveryStatus.CANCELED);
        request(consolidation(revertedPallet, shipment, 4));
        request(new DeliveryConsolidationCancellationRequestedIntegrationEvent(revertedPallet,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, List.of(shipment), at(5)));
        await(revertedPallet, delivery -> delivery.status() == DeliveryStatus.CANCELED);
        request(consolidation(pallet, shipment, 6));
        request(new DeliveryDepartmentsChangeRequestedIntegrationEvent(pallet, ORIGIN, OTHER_DEPARTMENT, at(7)));
        request(new DeliveryConsolidationCompletionRequestedIntegrationEvent(pallet, OTHER_DEPARTMENT,
                List.of(shipment), at(8)));

        final DeliverySnapshot palletDelivery = await(pallet, delivery -> delivery.status() == DeliveryStatus.CLOSED);
        final DeliverySnapshot shipmentDelivery = latest(shipment).orElseThrow();
        assertThat(palletDelivery.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(latest(revertedPallet).orElseThrow().cancelReason())
                .isEqualTo(DeliveryCancelReason.PALLET_LOADING_REVERTED);
        assertThat(shipmentDelivery.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(shipmentDelivery.currentDepartmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(count("deliveries", shipment)).isEqualTo(3);
        assertThat(latest(returned).orElseThrow().origin().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(latest(canceled).orElseThrow().cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
    }

    @Test
    void shouldIgnoreRepeatedRequest() {
        final DeliveryTargetDto shipment = shipment("301");

        request(creation(shipment, 0));
        request(creation(shipment, 0));
        request(new DeliveryDestinationChangeRequestedIntegrationEvent(shipment, OTHER_DEPARTMENT, at(1)));

        await(shipment, delivery -> OTHER_DEPARTMENT.equals(delivery.destination().departmentId()));
        assertThat(count("deliveries", shipment)).isEqualTo(1);
    }

    @Test
    void shouldRetryUnloadingUntilLoadingArrives() {
        final DeliveryTargetDto shipment = shipment("401");
        final DeliveryTargetDto pallet = pallet("PAL-401");
        request(creation(shipment, 0));
        await(shipment, delivery -> true);

        request(new DeliveryConsolidationCompletionRequestedIntegrationEvent(pallet, DESTINATION, List.of(shipment),
                at(2)));
        assertThat(record(DeliveryTopics.REQUESTS + ".delivery.retry-0", pallet).value()).contains("PAL-401");
        assertThat(latest(pallet)).isEmpty();
        request(consolidation(pallet, shipment, 1));

        await(pallet, delivery -> delivery.status() == DeliveryStatus.CLOSED);
        final DeliverySnapshot resumed = latest(shipment).orElseThrow();
        assertThat(resumed.status()).isNotEqualTo(DeliveryStatus.CANCELED);
        assertThat(resumed.currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldMoveUnloadingWithoutLoadingToDeadLetterTopic() {
        final DeliveryTargetDto pallet = pallet("PAL-501");

        request(new DeliveryConsolidationCompletionRequestedIntegrationEvent(pallet, DESTINATION, List.of(), at(1)));

        assertThat(record(DeliveryTopics.REQUESTS + ".delivery.dlt", pallet).value()).contains("PAL-501");
        assertThat(latest(pallet)).isEmpty();
    }

    @Test
    void shouldNotCancelDeliveryOfAnotherTenant() {
        final DeliveryTargetDto shipment = shipment("601");
        request(creation(shipment, 0));
        await(shipment, delivery -> true);

        request(OTHER_TENANT, new DeliveryCancellationRequestedIntegrationEvent(shipment,
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(1)));

        assertThat(record(DeliveryTopics.REQUESTS + ".delivery.dlt", shipment).value()).contains("601");
        assertThat(latest(shipment).orElseThrow().status()).isEqualTo(DeliveryStatus.CREATED);
    }

    private void request(final DeliveryRequestedIntegrationEvent request) {
        request(TENANT, request);
    }

    private void request(final TenantId tenantId, final DeliveryRequestedIntegrationEvent request) {
        this.tenantContext.runAs(tenantId, USER_ID, ORIGIN, () -> this.transactionTemplate.executeWithoutResult(
                status -> this.integrationEventPublisher.publish(request)));
    }

    private Optional<DeliverySnapshot> latest(final DeliveryTargetDto target) {
        return this.tenantContext.runAs(TENANT, USER_ID, ORIGIN, () -> this.transactionTemplate.execute(
                status -> this.deliveryFinder.findLatest(new DeliveryTarget(target.type(), target.id()))
                        .map(Delivery::snapshot)));
    }

    private DeliverySnapshot await(final DeliveryTargetDto target, final Predicate<DeliverySnapshot> condition) {
        await(() -> latest(target).filter(condition).isPresent());
        return latest(target).orElseThrow();
    }

    private static void await(final BooleanSupplier condition) {
        final long deadline = System.nanoTime() + TIMEOUT.toNanos();
        while (!condition.getAsBoolean()) {
            assertThat(System.nanoTime()).as("Condition not met within " + TIMEOUT).isLessThan(deadline);
            try {
                Thread.sleep(200);
            } catch (final InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(exception);
            }
        }
    }

    private int count(final String table, final DeliveryTargetDto target) {
        return this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE target_id = ?",
                Integer.class, target.id());
    }

    private int publishedFor(final DeliverySnapshot delivery) {
        return this.jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM integration_event_outbox
                 WHERE topic = ? AND message_key = ? AND status = 'PUBLISHED'
                """, Integer.class, DeliveryTopics.EVENTS, String.valueOf(delivery.deliveryId().getId()));
    }

    private static ConsumerRecord<String, String> record(final String topic, final DeliveryTargetDto target) {
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "reader-" + topic,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"),
                new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(topic));
            final long deadline = System.nanoTime() + TIMEOUT.toNanos();
            while (System.nanoTime() < deadline) {
                for (final ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (target.id().equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No record for " + target + " on " + topic);
    }

    private static DeliveryCreationRequestedIntegrationEvent creation(final DeliveryTargetDto target,
                                                                      final int second) {
        return new DeliveryCreationRequestedIntegrationEvent(target, route(DeliveryMethod.COURIER), true, at(second));
    }

    private static DeliveryConsolidationRequestedIntegrationEvent consolidation(final DeliveryTargetDto pallet,
                                                                                final DeliveryTargetDto shipment,
                                                                                final int second) {
        return new DeliveryConsolidationRequestedIntegrationEvent(pallet, route(DeliveryMethod.DEPARTMENT),
                List.of(shipment), at(second));
    }

    private static DeliveryRouteDto route(final DeliveryMethod method) {
        return new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, method, null);
    }

    private static Instant at(final int second) {
        return REQUESTED_AT.plusSeconds(second);
    }

    private static DeliveryTargetDto shipment(final String id) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, id);
    }

    private static DeliveryTargetDto pallet(final String id) {
        return new DeliveryTargetDto(DeliveryTargetType.PALLET, id);
    }

    @SpringBootConfiguration
    @EntityScan(basePackageClasses = {DeliveryEntity.class, OutboxEventEntity.class})
    @EnableJpaRepositories(basePackageClasses = OutboxEventJpaRepository.class)
    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, JdbcTemplateAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class, DataJpaRepositoriesAutoConfiguration.class,
            TransactionAutoConfiguration.class, JacksonAutoConfiguration.class, KafkaAutoConfiguration.class})
    @Import({EventOutboxConfiguration.class, KafkaConfiguration.class, TenantContext.class,
            TenantIntegrationEventContext.class, SpringDomainEventPublisher.class, DeliveryConfiguration.class,
            DeliveryIntegrationEventTranslator.class, DeliveryAuditLogTranslator.class})
    static class TestApplication {

        @Bean
        TenantContextProvider tenantContextProvider() {
            return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                    .map(UsernameTenantPasswordAuthenticationToken.class::cast)
                    .map(authentication -> new TenantDetails(authentication.getTenantId(),
                            authentication.getPrincipal() instanceof final UserId userId ? userId : null,
                            authentication.getDepartmentId()));
        }
    }
}
