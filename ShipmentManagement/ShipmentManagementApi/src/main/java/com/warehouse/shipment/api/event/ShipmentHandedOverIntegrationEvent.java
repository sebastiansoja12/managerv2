package com.warehouse.shipment.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.event.integration.context.OperatorAwareContext;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.shipment.api.event.snapshot.HandoverReceiptData;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "shipment.handed-over", version = 1, topic = ShipmentTopics.HANDED_OVER)
public class ShipmentHandedOverIntegrationEvent extends OperatorAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final ShipmentId shipmentId;

    private final SignatureId signatureId;

    private final HandoverReceiptData handoverReceipt;

    private final Instant handedOverAt;

    @JsonCreator
    public ShipmentHandedOverIntegrationEvent(@JsonProperty("shipmentId") final ShipmentId shipmentId,
                                              @JsonProperty("signatureId") final SignatureId signatureId,
                                              @JsonProperty("handoverReceipt") final HandoverReceiptData handoverReceipt,
                                              @JsonProperty("handedOverAt") final Instant handedOverAt) {
        this.shipmentId = shipmentId;
        this.signatureId = signatureId;
        this.handoverReceipt = handoverReceipt;
        this.handedOverAt = handedOverAt;
    }

    @JsonProperty("shipmentId")
    public ShipmentId shipmentId() {
        return shipmentId;
    }

    @JsonProperty("signatureId")
    public SignatureId signatureId() {
        return signatureId;
    }

    @JsonProperty("handoverReceipt")
    public HandoverReceiptData handoverReceipt() {
        return handoverReceipt;
    }

    @JsonProperty("handedOverAt")
    public Instant handedOverAt() {
        return handedOverAt;
    }

    @Override
    public String eventKey() {
        return String.valueOf(this.shipmentId.getValue());
    }
}
