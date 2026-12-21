package com.warehouse.mail.infrastructure.adapter.primary.kafka.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "handover-token.issued", topic = "handover-token.issued")
public record HandoverTokenIssuedIntegrationEvent(
        UUID eventId,
        ShipmentId shipmentId,
        TrackingNumber trackingNumber,
        OperatorId operatorId,
        String code,
        String recipientEmail,
        String recipientFirstName,
        String recipientCountryCode,
        Instant expiresAt,
        Instant occurredAt) implements IntegrationEvent {

    @Override
    public String toString() {
        return "HandoverTokenIssuedIntegrationEvent[eventId=" + eventId + ", shipmentId=" + shipmentId
                + ", trackingNumber=" + trackingNumber + ", operatorId=" + operatorId + ", expiresAt=" + expiresAt
                + ", occurredAt=" + occurredAt + "]";
    }
}
