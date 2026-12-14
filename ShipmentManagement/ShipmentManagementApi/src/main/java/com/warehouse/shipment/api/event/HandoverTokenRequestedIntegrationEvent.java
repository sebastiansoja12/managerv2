package com.warehouse.shipment.api.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@IntegrationEventType(value = "handover-token.requested", version = 1, topic = ShipmentTopics.HANDOVER_TOKEN_REQUESTED)
public record HandoverTokenRequestedIntegrationEvent(UUID requestId,
                                                     ShipmentId shipmentId,
                                                     TrackingNumber trackingNumber,
                                                     OperatorId operatorId,
                                                     String recipientEmail,
                                                     String recipientFirstName,
                                                     String recipientCountryCode,
                                                     Instant requestedAt)
        implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return String.valueOf(shipmentId.getValue());
    }

    @Override
    public String toString() {
        return "HandoverTokenRequestedIntegrationEvent[requestId=" + requestId + ", shipmentId=" + shipmentId
                + ", trackingNumber=" + trackingNumber + ", operatorId=" + operatorId + ", requestedAt="
                + requestedAt + "]";
    }
}
