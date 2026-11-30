package com.warehouse.shipment.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "shipment.destination.changed", version = 1, topic = ShipmentTopics.EVENTS)
public class ShipmentDestinationChangedIntegrationEvent extends ShipmentChangedIntegrationEvent implements IntegrationEvent {

    private final DepartmentId destinationDepartmentId;

    public ShipmentDestinationChangedIntegrationEvent(final ShipmentEventData shipmentEventData) {
        this(shipmentEventData, null);
    }

    @JsonCreator
    public ShipmentDestinationChangedIntegrationEvent(
            @JsonProperty("payload") final ShipmentEventData shipmentEventData,
            @JsonProperty("destinationDepartmentId") final DepartmentId destinationDepartmentId) {
        super(shipmentEventData);
        this.destinationDepartmentId = destinationDepartmentId;
    }

    @JsonProperty("destinationDepartmentId")
    public DepartmentId destinationDepartmentId() {
        return destinationDepartmentId;
    }
}
