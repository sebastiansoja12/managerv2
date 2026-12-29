package com.warehouse.shipment.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.shipment.application.service.ShipmentChangeDetector;
import com.warehouse.shipment.domain.enumeration.ShipmentAuditLogType;
import com.warehouse.shipment.domain.event.ShipmentAcceptedInDepartment;
import com.warehouse.shipment.domain.event.ShipmentHandedOver;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentChanged;
import com.warehouse.shipment.domain.event.ShipmentCollected;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.event.ShipmentDocumentAdded;
import com.warehouse.shipment.domain.event.ShipmentLocked;
import com.warehouse.shipment.domain.event.ShipmentNoteAdded;
import com.warehouse.shipment.domain.event.ShipmentRecipientChanged;
import com.warehouse.shipment.domain.event.ShipmentRedirected;
import com.warehouse.shipment.domain.event.ShipmentRerouted;
import com.warehouse.shipment.domain.event.ShipmentReturnCanceled;
import com.warehouse.shipment.domain.event.ShipmentReturned;
import com.warehouse.shipment.domain.event.ShipmentReturnedCompleted;
import com.warehouse.shipment.domain.event.ShipmentSenderChanged;
import com.warehouse.shipment.domain.event.ShipmentSent;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.event.ShipmentTypeChanged;
import com.warehouse.shipment.domain.vo.ShipmentFieldChange;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class ShipmentAuditLogTranslator {

    private final ShipmentChangeDetector shipmentChangeDetector;

    public ShipmentAuditLogTranslator(final ShipmentChangeDetector shipmentChangeDetector) {
        this.shipmentChangeDetector = shipmentChangeDetector;
    }

    @IntegrationEventTranslation
    public List<AuditLogEntryIntegrationEvent> translate(final ShipmentChanged event) {
        return auditLogType(event)
                .map(type -> List.of(entry(event.shipmentId(), type, changes(event), event.getTimestamp())))
                .orElse(List.of());
    }

    @IntegrationEventTranslation
    public AuditLogEntryIntegrationEvent translate(final ShipmentNoteAdded event) {
        return entry(event.getShipmentId(), ShipmentAuditLogType.NOTE_ADDED,
                List.of(new ShipmentFieldChange("note.internal", null, String.valueOf(event.isInternal()))),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public AuditLogEntryIntegrationEvent translate(final ShipmentDocumentAdded event) {
        return entry(event.getShipmentId(), ShipmentAuditLogType.DOCUMENT_ADDED,
                List.of(new ShipmentFieldChange("document.filename", null, event.getFilename())),
                event.getTimestamp());
    }

    private AuditLogEntryIntegrationEvent entry(final ShipmentId shipmentId,
                                                final ShipmentAuditLogType type,
                                                final List<ShipmentFieldChange> changes,
                                                final Instant occurredAt) {
        return new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.SHIPMENT,
                AuditLogResourceIdDto.of(shipmentId.getValue()),
                type.name(),
                changes.stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                occurredAt));
    }

    private Optional<ShipmentAuditLogType> auditLogType(final ShipmentChanged event) {
        return Optional.ofNullable(switch (event) {
            case final ShipmentCreated ignored -> ShipmentAuditLogType.CREATED;
            case final ShipmentSenderChanged ignored -> ShipmentAuditLogType.SENDER_CHANGED;
            case final ShipmentRecipientChanged ignored -> ShipmentAuditLogType.RECIPIENT_CHANGED;
            case final ShipmentTypeChanged ignored -> ShipmentAuditLogType.TYPE_CHANGED;
            case final ShipmentRerouted ignored -> ShipmentAuditLogType.REROUTED;
            case final ShipmentCanceled ignored -> ShipmentAuditLogType.CANCELED;
            case final ShipmentLocked ignored -> ShipmentAuditLogType.LOCKED;
            case final ShipmentSent ignored -> ShipmentAuditLogType.SENT;
            case final ShipmentCollected ignored -> ShipmentAuditLogType.COLLECTED;
            case final ShipmentDelivered ignored -> ShipmentAuditLogType.DELIVERED;
            case final ShipmentRedirected ignored -> ShipmentAuditLogType.REDIRECTED;
            case final ShipmentReturned ignored -> ShipmentAuditLogType.RETURNED;
            case final ShipmentReturnedCompleted ignored -> ShipmentAuditLogType.RETURN_COMPLETED;
            case final ShipmentReturnCanceled ignored -> ShipmentAuditLogType.STATUS_CHANGED;
            case final ShipmentAcceptedInDepartment ignored -> ShipmentAuditLogType.STATUS_CHANGED;
            case final ShipmentHandedOver ignored -> ShipmentAuditLogType.STATUS_CHANGED;
            case final ShipmentStatusChanged statusChanged
                    when statusChanged.getClass() == ShipmentStatusChanged.class -> ShipmentAuditLogType.STATUS_CHANGED;
            default -> null;
        });
    }

    private List<ShipmentFieldChange> changes(final ShipmentChanged event) {
        return event.getPreviousSnapshot()
                .map(previousSnapshot -> this.shipmentChangeDetector.detect(previousSnapshot, event.getSnapshot()))
                .orElseGet(() -> event instanceof ShipmentStatusChanged
                        ? this.shipmentChangeDetector.currentStatus(event.getSnapshot())
                        : List.of());
    }
}
