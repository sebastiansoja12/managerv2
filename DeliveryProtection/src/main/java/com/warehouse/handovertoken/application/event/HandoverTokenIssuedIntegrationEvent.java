package com.warehouse.handovertoken.application.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@IntegrationEventType(value = "handover-token.issued", topic = HandoverTokenTopics.ISSUED)
public record HandoverTokenIssuedIntegrationEvent(
        UUID eventId,
        ShipmentId shipmentId,
        TrackingNumber trackingNumber,
        TenantId tenantId,
        String code,
        String recipientEmail,
        String recipientFirstName,
        String recipientCountryCode,
        Instant expiresAt,
        Instant occurredAt) implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return String.valueOf(shipmentId.value());
    }

    @Override
    public String toString() {
        return "HandoverTokenIssuedIntegrationEvent[eventId=" + eventId + ", shipmentId=" + shipmentId
                + ", trackingNumber=" + trackingNumber + ", tenantId=" + tenantId + ", expiresAt=" + expiresAt
                + ", occurredAt=" + occurredAt + "]";
    }
}
