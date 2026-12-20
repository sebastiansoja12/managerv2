package com.warehouse.shipment.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.HandoverReceiptData;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

@IntegrationEventType(value = "shipment.delivered", version = 1, topic = ShipmentTopics.DELIVERED)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentDeliveredIntegrationEvent extends ShipmentChangedIntegrationEvent implements IntegrationEvent {

    private final HandoverReceiptData handoverReceipt;

    public ShipmentDeliveredIntegrationEvent(final ShipmentEventData shipmentEventData) {
        this(shipmentEventData, null);
    }

    @JsonCreator
    public ShipmentDeliveredIntegrationEvent(@JsonProperty("payload") final ShipmentEventData shipmentEventData,
                                             @JsonProperty("handoverReceipt") final HandoverReceiptData handoverReceipt) {
        super(shipmentEventData);
        this.handoverReceipt = handoverReceipt;
    }

    @JsonProperty("handoverReceipt")
    public HandoverReceiptData handoverReceipt() {
        return handoverReceipt;
    }
}
