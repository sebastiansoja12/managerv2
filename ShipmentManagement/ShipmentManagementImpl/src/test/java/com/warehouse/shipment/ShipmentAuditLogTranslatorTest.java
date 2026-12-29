package com.warehouse.shipment;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.publication.DomainEventTranslationBridge;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.shipment.application.listener.ShipmentAuditLogTranslator;
import com.warehouse.shipment.application.service.ShipmentChangeDetector;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentDocumentAdded;
import com.warehouse.shipment.domain.event.ShipmentRecipientChanged;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipmentAuditLogTranslatorTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-11-27T10:00:00Z");

    private final List<IntegrationEvent> published = new ArrayList<>();
    private final DomainEventTranslationBridge bridge = bridge();

    @Test
    void shouldPublishChangedRecipientFields() {
        final Shipment shipment = DataTestCreator.shipment();
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.changeRecipient(Party.builder()
                .firstName("test")
                .lastName("test")
                .city("Gliwice")
                .street("test")
                .postalCode("44-100")
                .telephoneNumber("123")
                .email("test@test.pl")
                .countryCode(CountryCode.DE)
                .build());

        this.bridge.onDomainEvent(new ShipmentRecipientChanged(previousSnapshot, shipment.snapshot(), OCCURRED_AT));

        final AuditLogEntryIntegrationEvent event = publishedEvent();
        assertEquals(AuditLogResourceTypeDto.SHIPMENT, event.payload().resourceType());
        assertEquals("RECIPIENT_CHANGED", event.payload().action());
        assertEquals(OCCURRED_AT, event.payload().occurredAt());
        assertEquals(List.of(
                new AuditLogChangeDto("recipient.postalCode", "00-000", "44-100"),
                new AuditLogChangeDto("recipient.city", "test", "Gliwice")), event.payload().changes());
    }

    @Test
    void shouldPublishCurrentStatusWhenPreviousSnapshotIsMissing() {
        final Shipment shipment = DataTestCreator.shipment();

        this.bridge.onDomainEvent(new ShipmentStatusChanged(shipment.snapshot(), OCCURRED_AT));

        final AuditLogEntryIntegrationEvent event = publishedEvent();
        assertEquals("STATUS_CHANGED", event.payload().action());
        assertEquals(List.of(new AuditLogChangeDto("shipmentStatus", null,
                String.valueOf(shipment.getShipmentStatus()))), event.payload().changes());
    }

    @Test
    void shouldPublishAddedDocument() {
        final Shipment shipment = DataTestCreator.shipment();

        this.bridge.onDomainEvent(new ShipmentDocumentAdded(shipment.getShipmentId(), "label.pdf", OCCURRED_AT));

        final AuditLogEntryIntegrationEvent event = publishedEvent();
        assertEquals("DOCUMENT_ADDED", event.payload().action());
        assertEquals(List.of(new AuditLogChangeDto("document.filename", null, "label.pdf")),
                event.payload().changes());
    }

    @Test
    void shouldIgnoreDestinationChangedBecauseRecipientChangeIsRecorded() {
        final Shipment shipment = DataTestCreator.shipment();

        this.bridge.onDomainEvent(new ShipmentDestinationChanged(shipment.snapshot(), new DepartmentId(8L),
                OCCURRED_AT));

        assertTrue(this.published.isEmpty());
    }

    private AuditLogEntryIntegrationEvent publishedEvent() {
        assertEquals(1, this.published.size());
        return (AuditLogEntryIntegrationEvent) this.published.getFirst();
    }

    private DomainEventTranslationBridge bridge() {
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        registry.postProcessAfterInitialization(new ShipmentAuditLogTranslator(new ShipmentChangeDetector()),
                "shipmentAuditLogTranslator");
        return new DomainEventTranslationBridge(registry, this.published::add);
    }
}
