package com.warehouse.shipment.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryData;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

@IntegrationEventType(value = "shipment.created", version = 1, topic = ShipmentTopics.CREATED)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentCreatedIntegrationEvent extends ShipmentChangedIntegrationEvent implements IntegrationEvent {

    private final ShipmentDeliveryData delivery;

    private final DepartmentId derivedDestinationDepartmentId;

    public ShipmentCreatedIntegrationEvent(final ShipmentEventData shipmentEventData,
                                           final ShipmentDeliveryData shipmentDeliveryData) {
        this(shipmentEventData, shipmentDeliveryData, null);
    }

    @JsonCreator
    public ShipmentCreatedIntegrationEvent(
            @JsonProperty("payload") final ShipmentEventData shipmentEventData,
            @JsonProperty("delivery") final ShipmentDeliveryData shipmentDeliveryData,
            @JsonProperty("derivedDestinationDepartmentId") final DepartmentId derivedDestinationDepartmentId) {
        super(shipmentEventData);
        this.delivery = shipmentDeliveryData;
        this.derivedDestinationDepartmentId = derivedDestinationDepartmentId;
    }

    @JsonProperty("derivedDestinationDepartmentId")
    public DepartmentId derivedDestinationDepartmentId() {
        return derivedDestinationDepartmentId;
    }

    @JsonProperty("delivery")
    public ShipmentDeliveryData delivery() {
        return delivery;
    }
}
