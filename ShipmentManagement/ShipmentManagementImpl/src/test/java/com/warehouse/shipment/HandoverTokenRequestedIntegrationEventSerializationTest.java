package com.warehouse.shipment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.warehouse.commonassets.event.integration.context.OperatorIntegrationEventContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventRepository;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxTracing;
import com.warehouse.eventoutbox.outbox.domain.model.OutboxEvent;
import com.warehouse.eventoutbox.outbox.domain.service.OutboxEventFactory;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.EventMetadataFactory;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.IntegrationEventOutboxAdapter;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.mapper.OutboxEventHeadersMapper;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.mapper.OutboxEventPayloadMapper;
import com.warehouse.shipment.api.event.HandoverTokenRequestedIntegrationEvent;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class HandoverTokenRequestedIntegrationEventSerializationTest {

    private static final Instant STORED_AT = Instant.parse("2026-12-13T10:05:00Z");

    private final OutboxEventRepository outboxEventRepository = mock(OutboxEventRepository.class);

    @Test
    void shouldSerializeRequestForDeliveryProtectionThroughManagerOutbox() {
        final HandoverTokenRequestedIntegrationEvent request = new HandoverTokenRequestedIntegrationEvent(
                UUID.fromString("5f1d2c3e-1a2b-4c5d-8e9f-0a1b2c3d4e5f"), new ShipmentId(1L),
                new TrackingNumber("TRK-1"), new OperatorId(7L), "recipient@example.com", "Anna", "PL",
                Instant.parse("2026-12-13T10:00:00Z"));

        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class))
                .withPropertyValues("spring.jackson.use-jackson2-defaults=true")
                .run(context -> outboxAdapter(context.getBean(ObjectMapper.class)).publish(request));

        final OutboxEvent stored = stored();
        assertThat(stored.getTopic()).isEqualTo("handover-token.requested");
        assertThat(stored.getEventType()).isEqualTo("handover-token.requested");
        assertThat(stored.getMessageKey()).isEqualTo("1");
        assertThat(stored.getHeaders()).containsEntry("operatorId", "7");
        final JsonNode payload = JsonMapper.builder().build().readTree(stored.getPayload());
        assertThat(payload.get("requestId").asString()).isEqualTo("5f1d2c3e-1a2b-4c5d-8e9f-0a1b2c3d4e5f");
        assertThat(payload.get("shipmentId").get("value").asLong()).isEqualTo(1L);
        assertThat(payload.get("trackingNumber").get("value").asString()).isEqualTo("TRK-1");
        assertThat(payload.get("operatorId").get("value").asLong()).isEqualTo(7L);
        assertThat(payload.get("recipientEmail").asString()).isEqualTo("recipient@example.com");
        assertThat(payload.get("recipientFirstName").asString()).isEqualTo("Anna");
        assertThat(payload.get("recipientCountryCode").asString()).isEqualTo("PL");
        assertThat(payload.get("requestedAt").asString()).isEqualTo("2026-12-13T10:00:00Z");
    }

    private IntegrationEventOutboxAdapter outboxAdapter(final ObjectMapper objectMapper) {
        final OperatorContextProvider operatorContextProvider = () -> Optional.of(
                new OperatorDetails(new OperatorId(7L), new UserId(3L), new DepartmentId(5L)));
        final OperatorIntegrationEventContext eventContext = new OperatorIntegrationEventContext(
                new StaticListableBeanFactory(Map.of("operatorContextProvider", operatorContextProvider))
                        .getBeanProvider(OperatorContextProvider.class));
        final IntegrationEventRegistry registry = new IntegrationEventRegistry();
        registry.register(HandoverTokenRequestedIntegrationEvent.class);
        return new IntegrationEventOutboxAdapter(
                registry,
                this.outboxEventRepository,
                new EventMetadataFactory(eventContext, Clock.fixed(STORED_AT, ZoneOffset.UTC), "manager-application"),
                new OutboxEventHeadersMapper(true),
                new OutboxEventPayloadMapper(objectMapper, true, eventContext),
                new OutboxEventFactory(() -> false),
                OutboxTracing.NOOP,
                () -> { });
    }

    private OutboxEvent stored() {
        final ArgumentCaptor<OutboxEvent> outboxEvent = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(this.outboxEventRepository).save(outboxEvent.capture());
        return outboxEvent.getValue();
    }
}
