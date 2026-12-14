package com.warehouse.handovertoken;

import static com.warehouse.handovertoken.HandoverTokenFixture.OPERATOR_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.RECIPIENT;
import static com.warehouse.handovertoken.HandoverTokenFixture.LIFETIME;
import static com.warehouse.handovertoken.HandoverTokenFixture.SHIPMENT_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.TRACKING_NUMBER;
import static com.warehouse.handovertoken.HandoverTokenFixture.requestId;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestConstructor;

import com.warehouse.deliveryprotection.event.DeliveryProtectionIntegrationEventContext;
import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity.OutboxEventEntity;
import com.warehouse.handovertoken.application.listener.HandoverTokenIntegrationEventTranslator;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.configuration.HandoverTokenConfiguration;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenReadRepository;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;

@SpringBootTest(classes = HandoverTokenIntegrationTest.HandoverTokenIntegrationTestConfiguration.class,
        properties = {
                "spring.jackson.use-jackson2-defaults=true",
                "manager.events.outbox.enabled=true",
                "manager.events.outbox.relay.enabled=false",
                "manager.events.consumer.retry.enabled=false"
        })
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class HandoverTokenIntegrationTest {

    private static final Instant REQUESTED_AT = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    private final HandoverTokenPort handoverTokenPort;
    private final HandoverTokenReadRepository handoverTokens;
    private final OutboxEventJpaRepository outbox;
    private final JdbcTemplate jdbc;

    HandoverTokenIntegrationTest(final HandoverTokenPort handoverTokenPort,
                                 final HandoverTokenReadRepository handoverTokens,
                                 final OutboxEventJpaRepository outbox, final JdbcTemplate jdbc) {
        this.handoverTokenPort = handoverTokenPort;
        this.handoverTokens = handoverTokens;
        this.outbox = outbox;
        this.jdbc = jdbc;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
    @EntityScan(basePackageClasses = {HandoverTokenEntity.class, OutboxEventEntity.class})
    @EnableJpaRepositories(basePackageClasses = {HandoverTokenReadRepository.class, OutboxEventJpaRepository.class})
    @Import({EventOutboxConfiguration.class, HandoverTokenConfiguration.class,
            HandoverTokenIntegrationEventTranslator.class, DeliveryProtectionIntegrationEventContext.class})
    static class HandoverTokenIntegrationTestConfiguration {
    }

    @BeforeEach
    void setUp() {
        handoverTokens.deleteAll();
        outbox.deleteAll();
    }

    @Test
    void shouldStoreCodeEventInOutbox() {
        handoverTokenPort.issue(command());

        assertThat(handoverTokens.count()).isEqualTo(1L);
        final List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT topic, message_key, payload, headers FROM integration_event_outbox WHERE event_type = ?",
                "handover-token.issued");
        assertThat(rows).hasSize(1);
        final Map<String, Object> row = rows.get(0);
        assertThat(row.get("TOPIC")).isEqualTo("handover-token.issued");
        assertThat(row.get("MESSAGE_KEY")).isEqualTo("1");
        assertThat(String.valueOf(row.get("HEADERS"))).contains("\"operatorId\":\"7\"")
                .doesNotContain("departmentId");
        assertThat(String.valueOf(row.get("PAYLOAD")))
                .contains("\"shipmentId\":{\"value\":1}", "\"operatorId\":{\"value\":7}",
                        "\"trackingNumber\":{\"value\":\"TRK-1\"}", "\"recipientEmail\":\"recipient@example.com\"")
                .containsPattern("\"code\":\"\\d{6}\"")
                .contains("\"expiresAt\":\"" + REQUESTED_AT.plus(LIFETIME) + "\"")
                .containsPattern("\"occurredAt\":\"\\d{4}-\\d{2}-\\d{2}T[\\d:.]+Z\"");
    }

    @Test
    void shouldNotPublishForRepeatedRequest() {
        final IssueHandoverTokenCommand command = command();

        handoverTokenPort.issue(command);
        handoverTokenPort.issue(command);

        assertThat(handoverTokens.count()).isEqualTo(1L);
        assertThat(outboxCount("handover-token.issued")).isEqualTo(1L);
    }

    private IssueHandoverTokenCommand command() {
        return new IssueHandoverTokenCommand(requestId(1L), SHIPMENT_ID, TRACKING_NUMBER, OPERATOR_ID, RECIPIENT,
                REQUESTED_AT);
    }

    private Long outboxCount(final String eventType) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM integration_event_outbox WHERE event_type = ?", Long.class,
                eventType);
    }
}
