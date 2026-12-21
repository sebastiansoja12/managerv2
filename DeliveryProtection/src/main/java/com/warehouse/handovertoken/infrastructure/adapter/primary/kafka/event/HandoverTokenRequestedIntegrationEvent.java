package com.warehouse.handovertoken.infrastructure.adapter.primary.kafka.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "handover-token.requested", topic = "handover-token.requested")
public record HandoverTokenRequestedIntegrationEvent(
        UUID requestId,
        ShipmentId shipmentId,
        TrackingNumber trackingNumber,
        OperatorId operatorId,
        String recipientEmail,
        String recipientFirstName,
        String recipientCountryCode,
        Instant requestedAt) implements IntegrationEvent {

    public HandoverTokenRequestedIntegrationEvent {
        Objects.requireNonNull(requestId, "requestId is required");
        Objects.requireNonNull(shipmentId, "shipmentId is required");
        Objects.requireNonNull(trackingNumber, "trackingNumber is required");
        Objects.requireNonNull(operatorId, "operatorId is required");
        Objects.requireNonNull(requestedAt, "requestedAt is required");
        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException("recipientEmail is required");
        }
    }

    @Override
    public String toString() {
        return "HandoverTokenRequestedIntegrationEvent[requestId=" + requestId + ", shipmentId=" + shipmentId
                + ", trackingNumber=" + trackingNumber + ", operatorId=" + operatorId + ", requestedAt="
                + requestedAt + "]";
    }
}
