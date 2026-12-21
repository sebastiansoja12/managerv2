package com.warehouse.mail.infrastructure.adapter.primary.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.kafka.support.converter.ConversionException;
import org.springframework.kafka.support.converter.RecordMessageConverter;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.kafka.infrastructure.config.KafkaConfiguration;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventTypeScanner;
import com.warehouse.mail.infrastructure.adapter.primary.kafka.event.HandoverTokenIssuedIntegrationEvent;

import tools.jackson.databind.json.JsonMapper;

class HandoverTokenIssuedContractTest {

    private static final String PAYLOAD_WRITTEN_BY_DELIVERY_PROTECTION = """
            {"eventId":"0a7f8116-4453-4900-83b7-912a2d333e6b","shipmentId":{"value":1},
            "trackingNumber":{"value":"TRK-1"},"operatorId":{"value":7},"code":"571964",
            "recipientEmail":"recipient@example.com","recipientFirstName":"Anna","recipientCountryCode":"PL",
            "expiresAt":"2026-12-14T10:00:00Z","occurredAt":"2026-12-13T20:38:06.476691Z",
            "eventType":"handover-token.issued","version":1}
            """;

    @Test
    void shouldReadEventWrittenByDeliveryProtectionOutbox() {
        final ConsumerRecord<String, String> record = new ConsumerRecord<>("handover-token.issued", 0, 0L, "1",
                PAYLOAD_WRITTEN_BY_DELIVERY_PROTECTION);
        header(record, "__TypeId__",
                "com.warehouse.handovertoken.application.event.HandoverTokenIssuedIntegrationEvent");
        header(record, "eventVersion", "1");
        header(record, "ce_type", "handover-token.issued");
        header(record, "operatorId", "7");

        final Object payload = converter().toMessage(record, null, null, HandoverTokenIssuedIntegrationEvent.class)
                .getPayload();

        assertThat(payload).isInstanceOf(HandoverTokenIssuedIntegrationEvent.class);
        final HandoverTokenIssuedIntegrationEvent event = (HandoverTokenIssuedIntegrationEvent) payload;
        assertThat(event.shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(event.trackingNumber()).isEqualTo(new TrackingNumber("TRK-1"));
        assertThat(event.operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(event.code()).isEqualTo("571964");
        assertThat(event.recipientEmail()).isEqualTo("recipient@example.com");
        assertThat(event.recipientFirstName()).isEqualTo("Anna");
        assertThat(event.recipientCountryCode()).isEqualTo("PL");
        assertThat(event.expiresAt()).isEqualTo(Instant.parse("2026-12-14T10:00:00Z"));
        assertThat(event.occurredAt()).isEqualTo(Instant.parse("2026-12-13T20:38:06.476691Z"));
    }

    @Test
    void shouldNotLeakRecipientOrCodeWhenPayloadIsMalformed() {
        final ConsumerRecord<String, String> record = new ConsumerRecord<>("handover-token.issued", 0, 0L, "1",
                PAYLOAD_WRITTEN_BY_DELIVERY_PROTECTION.replace("2026-12-14T10:00:00Z", "not-a-date"));
        header(record, "__TypeId__",
                "com.warehouse.handovertoken.application.event.HandoverTokenIssuedIntegrationEvent");
        header(record, "ce_type", "handover-token.issued");

        assertThatThrownBy(() -> converter().toMessage(record, null, null, HandoverTokenIssuedIntegrationEvent.class))
                .isInstanceOf(ConversionException.class)
                .satisfies(failure -> {
                    final StringBuilder messages = new StringBuilder();
                    for (Throwable current = failure; current != null; current = current.getCause()) {
                        messages.append(current.getMessage()).append(current).append('\n');
                    }
                    assertThat(messages.toString()).doesNotContain("571964").doesNotContain("recipient@example.com")
                            .doesNotContain("Anna");
                });
    }

    private RecordMessageConverter converter() {
        final IntegrationEventRegistry registry = new IntegrationEventTypeScanner(getClass().getClassLoader())
                .scan("com.warehouse.mail");
        final StaticListableBeanFactory beanFactory = new StaticListableBeanFactory(Map.of("registry", registry));
        return new KafkaConfiguration().kafkaRecordMessageConverter(JsonMapper.builder().build(),
                beanFactory.getBeanProvider(IntegrationEventRegistry.class));
    }

    private void header(final ConsumerRecord<String, String> record, final String name, final String value) {
        record.headers().add(name, value.getBytes(StandardCharsets.UTF_8));
    }
}
