package com.warehouse.shipment.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

@IntegrationEventType(value = "shipment.exception-reported", version = 1, topic = ShipmentTopics.EXCEPTION_REPORTED)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentExceptionReportedIntegrationEvent extends ShipmentChangedIntegrationEvent
        implements IntegrationEvent {

    private final ShipmentExceptionType exceptionType;

    @JsonCreator
    public ShipmentExceptionReportedIntegrationEvent(
            @JsonProperty("payload") final ShipmentEventData shipmentEventData,
            @JsonProperty("exceptionType") final ShipmentExceptionType exceptionType) {
        super(shipmentEventData);
        this.exceptionType = exceptionType;
    }

    @JsonProperty("exceptionType")
    public ShipmentExceptionType exceptionType() {
        return exceptionType;
    }
}
