package com.warehouse.handovertoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.support.converter.ConversionException;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.test.context.TestConstructor;

import com.warehouse.deliveryprotection.configuration.DeliveryProtectionKafkaConfiguration;
import com.warehouse.deliveryprotection.event.DeliveryProtectionIntegrationEventContext;
import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity.OutboxEventEntity;
import com.warehouse.handovertoken.application.listener.HandoverTokenIntegrationEventTranslator;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.configuration.HandoverTokenConfiguration;
import com.warehouse.handovertoken.infrastructure.adapter.primary.kafka.HandoverTokenRequestListener;
import com.warehouse.handovertoken.infrastructure.adapter.primary.kafka.event.HandoverTokenRequestedIntegrationEvent;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenReadRepository;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;

@SpringBootTest(classes = HandoverTokenRequestListenerTest.HandoverTokenRequestListenerTestConfiguration.class,
        properties = {
                "spring.jackson.use-jackson2-defaults=true",
                "manager.events.outbox.enabled=true",
                "manager.events.outbox.relay.enabled=false",
                "manager.events.consumer.retry.enabled=false"
        })
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class HandoverTokenRequestListenerTest {

    private static final String EMAIL = "recipient@example.com";
    private static final String FIRST_NAME = "Anna";
    private static final String REQUEST = """
            {"requestId":"5f1d2c3e-1a2b-4c5d-8e9f-0a1b2c3d4e5f","shipmentId":{"value":1},
            "trackingNumber":{"value":"TRK-1"},"operatorId":{"value":7},"recipientEmail":"recipient@example.com",
            "recipientFirstName":"Anna","recipientCountryCode":"PL","requestedAt":"%s"}
            """.formatted(Instant.now().truncatedTo(ChronoUnit.SECONDS));

    private final RecordMessageConverter recordMessageConverter;
    private final HandoverTokenPort handoverTokenPort;
    private final HandoverTokenReadRepository handoverTokens;
    private final OutboxEventJpaRepository outbox;

    HandoverTokenRequestListenerTest(final RecordMessageConverter recordMessageConverter,
                                     final HandoverTokenPort handoverTokenPort,
                                     final HandoverTokenReadRepository handoverTokens,
                                     final OutboxEventJpaRepository outbox) {
        this.recordMessageConverter = recordMessageConverter;
        this.handoverTokenPort = handoverTokenPort;
        this.handoverTokens = handoverTokens;
        this.outbox = outbox;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
    @EntityScan(basePackageClasses = {HandoverTokenEntity.class, OutboxEventEntity.class})
    @EnableJpaRepositories(basePackageClasses = {HandoverTokenReadRepository.class, OutboxEventJpaRepository.class})
    @Import({EventOutboxConfiguration.class, HandoverTokenConfiguration.class,
            HandoverTokenIntegrationEventTranslator.class, DeliveryProtectionIntegrationEventContext.class,
            DeliveryProtectionKafkaConfiguration.class})
    static class HandoverTokenRequestListenerTestConfiguration {
    }

    @BeforeEach
    void setUp() {
        handoverTokens.deleteAll();
        outbox.deleteAll();
    }

    @Test
    void shouldIssueTokenForRequestConvertedByProductionConverter() {
        final HandoverTokenRequestListener listener = new HandoverTokenRequestListener(handoverTokenPort);
        final Object payload = recordMessageConverter.toMessage(record(REQUEST), null, null,
                HandoverTokenRequestedIntegrationEvent.class).getPayload();

        listener.handle((HandoverTokenRequestedIntegrationEvent) payload);

        assertThat(payload).isInstanceOf(HandoverTokenRequestedIntegrationEvent.class);
        assertThat(handoverTokens.count()).isEqualTo(1L);
        assertThat(outbox.count()).isEqualTo(1L);
    }

    @Test
    void shouldNotLeakRecipientInFailureOfRequestWithoutShipmentId() {
        final ConsumerRecord<String, String> malformed = record(REQUEST.replace("\"shipmentId\"", "\"other\""));

        assertThatThrownBy(() -> recordMessageConverter.toMessage(malformed, null, null,
                HandoverTokenRequestedIntegrationEvent.class))
                .satisfies(failure -> assertThat(messages(failure)).doesNotContain(EMAIL).doesNotContain(FIRST_NAME));
        assertThat(handoverTokens.count()).isZero();
    }

    @Test
    void shouldNotLeakRecipientInFailureOfSyntacticallyBrokenRequest() {
        final ConsumerRecord<String, String> broken = record(REQUEST.replace("\"requestedAt\"", "broken \"requestedAt\""));

        assertThatThrownBy(() -> recordMessageConverter.toMessage(broken, null, null,
                HandoverTokenRequestedIntegrationEvent.class))
                .isInstanceOf(ConversionException.class)
                .satisfies(failure -> assertThat(messages(failure)).doesNotContain(EMAIL).doesNotContain(FIRST_NAME));
    }

    @Test
    void shouldNotLeakRecipientInFailureOfRequestWithBlankEmail() {
        final ConsumerRecord<String, String> malformed = record(REQUEST.replace(EMAIL, " "));

        assertThatThrownBy(() -> recordMessageConverter.toMessage(malformed, null, null,
                HandoverTokenRequestedIntegrationEvent.class))
                .satisfies(failure -> assertThat(messages(failure)).doesNotContain(FIRST_NAME));
    }

    private ConsumerRecord<String, String> record(final String payload) {
        final ConsumerRecord<String, String> record = new ConsumerRecord<>("handover-token.requested", 0, 0L, "1",
                payload);
        record.headers().add("__TypeId__", "com.warehouse.shipment.HandoverTokenRequestedIntegrationEvent"
                .getBytes(StandardCharsets.UTF_8));
        record.headers().add("ce_type", "handover-token.requested".getBytes(StandardCharsets.UTF_8));
        record.headers().add("eventVersion", "1".getBytes(StandardCharsets.UTF_8));
        record.headers().add("operatorId", "7".getBytes(StandardCharsets.UTF_8));
        return record;
    }

    private String messages(final Throwable failure) {
        final StringBuilder messages = new StringBuilder();
        Throwable current = failure;
        while (current != null) {
            messages.append(current.getMessage()).append(current).append('\n');
            current = current.getCause();
        }
        return messages.toString();
    }
}
