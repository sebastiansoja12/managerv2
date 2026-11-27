package com.warehouse.logisticsdelivery.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.publication.DomainEventTranslationBridge;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCanceled;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCreated;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;

class DeliveryAuditLogTranslatorTest {

    private final List<IntegrationEvent> published = new ArrayList<>();
    private final DomainEventTranslationBridge bridge = bridge();

    @Test
    void shouldPublishAuditLogEntryWhenDeliveryCreated() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        final Instant timestamp = Instant.parse("2026-11-27T10:00:00Z");

        bridge.onDomainEvent(new DeliveryCreated(delivery.snapshot(), timestamp));

        final AuditLogEntryIntegrationEvent event = publishedEvent();
        assertThat(event.payload().resourceType()).isEqualTo(AuditLogResourceTypeDto.DELIVERY);
        assertThat(event.payload().action()).isEqualTo("CREATED");
        assertThat(event.payload().occurredAt()).isEqualTo(timestamp);
        assertThat(event.payload().changes()).extracting(AuditLogChangeDto::field)
                .contains("originDepartmentId", "destinationDepartmentId")
                .doesNotContain("deliveryId", "token", "deliverySteps");
    }

    @Test
    void shouldResolveAuditActionFromDeliveryEvent() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(11L));

        bridge.onDomainEvent(new DeliveryModified(delivery.snapshot(), Instant.now()));
        bridge.onDomainEvent(new DeliveryCanceled(delivery.snapshot(), Instant.now()));

        assertThat(this.published).extracting(event -> ((AuditLogEntryIntegrationEvent) event).payload().action())
                .containsExactly("MODIFIED", "CANCELED");
    }

    private AuditLogEntryIntegrationEvent publishedEvent() {
        assertThat(this.published).hasSize(1);
        return (AuditLogEntryIntegrationEvent) this.published.getFirst();
    }

    private DomainEventTranslationBridge bridge() {
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        registry.postProcessAfterInitialization(new DeliveryAuditLogTranslator(), "deliveryAuditLogTranslator");
        return new DomainEventTranslationBridge(registry, this.published::add);
    }
}
