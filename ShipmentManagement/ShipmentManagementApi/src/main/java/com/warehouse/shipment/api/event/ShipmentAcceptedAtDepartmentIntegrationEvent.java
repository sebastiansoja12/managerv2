package com.warehouse.shipment.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "shipment.accepted-at-department", version = 1, topic = ShipmentTopics.EVENTS)
public class ShipmentAcceptedAtDepartmentIntegrationEvent extends ShipmentChangedIntegrationEvent implements IntegrationEvent {

    private final SupplierCode deliveringSupplierCode;

    @JsonCreator
    public ShipmentAcceptedAtDepartmentIntegrationEvent(@JsonProperty("payload") final ShipmentEventData shipmentEventData,
                                                        @JsonProperty("deliveringSupplierCode") final SupplierCode deliveringSupplierCode) {
        super(shipmentEventData);
        this.deliveringSupplierCode = deliveringSupplierCode;
    }

    public SupplierCode getDeliveringSupplierCode() {
        return deliveringSupplierCode;
    }
}
