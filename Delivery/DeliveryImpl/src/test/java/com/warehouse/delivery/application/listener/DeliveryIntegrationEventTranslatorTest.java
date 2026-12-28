package com.warehouse.delivery.application.listener;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryModifiedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTopics;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventDefinition;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventTypeScanner;
import com.warehouse.eventoutbox.publication.DomainEventTranslationBridge;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class DeliveryIntegrationEventTranslatorTest {

    private static final Instant TIMESTAMP = Instant.parse("2026-12-28T10:00:00Z");
    private static final DeliverySnapshot DELIVERY = failedDelivery().snapshot();
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final IntegrationEventRegistry eventTypes =
            new IntegrationEventTypeScanner(getClass().getClassLoader()).scan("com.warehouse.delivery");

    @ParameterizedTest
    @MethodSource("deliveryEvents")
    void shouldPublishEveryDeliveryChangeOnDeliveryTopic(final DeliveryChanged event, final String expectedType) {
        final DeliveryChangedIntegrationEvent published = publish(event);

        final IntegrationEventDefinition<?> definition = eventTypes.definitionOf(published.getClass());
        assertThat(definition.type()).isEqualTo(expectedType);
        assertThat(definition.topic()).isEqualTo(DeliveryTopics.EVENTS);
        assertThat(published.eventKey()).isEqualTo(DELIVERY.deliveryId().getId());
        assertThat(published.occurredAt()).isEqualTo(TIMESTAMP);
    }

    @Test
    void shouldDescribeShipmentDeliveryWithLastStep() {
        final DeliveryEventData payload =
                publish(new DeliveryAttemptRecorded(DELIVERY, TIMESTAMP)).payload();

        assertThat(payload.targetType()).isEqualTo("SHIPMENT");
        assertThat(payload.targetId()).isEqualTo("10");
        assertThat(payload.status()).isEqualTo(DeliveryStatus.IN_PROGRESS);
        assertThat(payload.originDepartmentId()).isEqualTo(ORIGIN);
        assertThat(payload.destinationDepartmentId()).isEqualTo(DESTINATION);
        assertThat(payload.stepCount()).isEqualTo(2);
        assertThat(payload.lastStep().status()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(payload.lastStep().attemptResult()).isEqualTo(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE);
        assertThat(payload.lastStep().supplierId()).isEqualTo(COURIER.supplierId());
    }

    @Test
    void shouldKeepPalletRouteReadableForPalletService() {
        final DeliveryChangedIntegrationEvent event =
                publish(new DeliveryModified(palletDelivery().snapshot(), TIMESTAMP));

        final JsonNode payload = JSON_MAPPER.valueToTree(event).get("payload");

        assertThat(payload.get("targetType").asString()).isEqualTo("PALLET");
        assertThat(payload.get("targetId").asString()).isEqualTo("PAL-1");
        assertThat(payload.get("originDepartmentId").get("value").asLong()).isEqualTo(1L);
        assertThat(payload.get("destinationDepartmentId").get("value").asLong()).isEqualTo(2L);
    }

    @Test
    void shouldReadPublishedEventBack() {
        final DeliveryChangedIntegrationEvent event = publish(new DeliveryModified(DELIVERY, TIMESTAMP));

        final DeliveryModifiedIntegrationEvent read = JSON_MAPPER.readValue(JSON_MAPPER.writeValueAsString(event),
                DeliveryModifiedIntegrationEvent.class);

        assertThat(read.payload()).isEqualTo(event.payload());
    }

    private static Stream<Arguments> deliveryEvents() {
        return Stream.of(
                Arguments.of(new DeliveryCreated(DELIVERY, TIMESTAMP), "delivery.created"),
                Arguments.of(new DeliveryAccepted(DELIVERY, TIMESTAMP), "delivery.accepted"),
                Arguments.of(new DeliveryModified(DELIVERY, TIMESTAMP), "delivery.modified"),
                Arguments.of(new DeliveryAttemptRecorded(DELIVERY, TIMESTAMP), "delivery.attempt-recorded"),
                Arguments.of(new DeliveryCompleted(DELIVERY, TIMESTAMP), "delivery.completed"),
                Arguments.of(new DeliveryCanceled(DELIVERY, TIMESTAMP), "delivery.canceled"));
    }

    private DeliveryChangedIntegrationEvent publish(final DeliveryChanged event) {
        final List<IntegrationEvent> published = new ArrayList<>();
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        registry.postProcessAfterInitialization(new DeliveryIntegrationEventTranslator(new DeliveryEventDataMapper()),
                "translator");
        new DomainEventTranslationBridge(registry, published::add).onDomainEvent(event);
        assertThat(published).hasSize(1);
        return (DeliveryChangedIntegrationEvent) published.getFirst();
    }
}
