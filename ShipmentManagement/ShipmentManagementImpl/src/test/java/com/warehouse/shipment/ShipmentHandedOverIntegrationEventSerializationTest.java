package com.warehouse.shipment;

import com.warehouse.shipment.api.event.snapshot.HandoverReceiptData;
import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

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
import com.warehouse.commonassets.identificator.SignatureId;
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
import com.warehouse.shipment.api.event.ShipmentHandedOverIntegrationEvent;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class ShipmentHandedOverIntegrationEventSerializationTest {

    private static final Instant STORED_AT = Instant.parse("2026-12-13T10:05:00Z");

    private static final Instant HANDED_OVER_AT = Instant.parse("2026-12-14T10:00:00Z");

    private final OutboxEventRepository outboxEventRepository = mock(OutboxEventRepository.class);

    @Test
    void shouldCarryOnlySignatureIdAndOperatorContextThroughOutbox() {
        publish(new ShipmentHandedOverIntegrationEvent(new ShipmentId(1L), new SignatureId(55L),
                new HandoverReceiptData(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5"), HANDED_OVER_AT));

        final OutboxEvent stored = stored();
        assertThat(stored.getTopic()).isEqualTo("shipment.handed-over");
        assertThat(stored.getMessageKey()).isEqualTo("1");
        assertThat(stored.getHeaders()).containsEntry("operatorId", "7")
                .containsEntry("userId", "3").containsEntry("departmentId", "5");
        final ShipmentHandedOverIntegrationEvent received = JsonMapper.builder().configureForJackson2().build()
                .readValue(stored.getPayload(), ShipmentHandedOverIntegrationEvent.class);
        assertThat(received.shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(received.signatureId()).isEqualTo(new SignatureId(55L));
        assertThat(received.handoverReceipt())
                .isEqualTo(new HandoverReceiptData(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5"));
        assertThat(received.handedOverAt()).isEqualTo(HANDED_OVER_AT);
        assertThat(received.userId()).isEqualTo(new UserId(3L));
    }

    @Test
    void shouldReadEventWithoutSignature() {
        publish(new ShipmentHandedOverIntegrationEvent(new ShipmentId(1L), null,
                new HandoverReceiptData(HandoverPlace.SAFE_PLACE, null, "za furtką"),
                HANDED_OVER_AT));

        assertThat(JsonMapper.builder().configureForJackson2().build()
                .readValue(stored().getPayload(), ShipmentHandedOverIntegrationEvent.class).signatureId()).isNull();
    }

    private void publish(final ShipmentHandedOverIntegrationEvent event) {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class))
                .withPropertyValues("spring.jackson.use-jackson2-defaults=true")
                .run(context -> outboxAdapter(context.getBean(ObjectMapper.class)).publish(event));
    }

    private IntegrationEventOutboxAdapter outboxAdapter(final ObjectMapper objectMapper) {
        final OperatorContextProvider operatorContextProvider = () -> Optional.of(
                new OperatorDetails(new OperatorId(7L), new UserId(3L), new DepartmentId(5L)));
        final OperatorIntegrationEventContext eventContext = new OperatorIntegrationEventContext(
                new StaticListableBeanFactory(Map.of("operatorContextProvider", operatorContextProvider))
                        .getBeanProvider(OperatorContextProvider.class));
        final IntegrationEventRegistry registry = new IntegrationEventRegistry();
        registry.register(ShipmentHandedOverIntegrationEvent.class);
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
