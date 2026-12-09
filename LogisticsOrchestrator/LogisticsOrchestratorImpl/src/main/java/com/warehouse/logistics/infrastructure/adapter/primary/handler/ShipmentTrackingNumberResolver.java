package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import java.util.function.Function;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.ShipmentIdentificationPort;

public class ShipmentTrackingNumberResolver implements Function<ShipmentId, String> {

    private final ShipmentIdentificationPort shipmentIdentificationPort;

    public ShipmentTrackingNumberResolver(final ShipmentIdentificationPort shipmentIdentificationPort) {
        this.shipmentIdentificationPort = shipmentIdentificationPort;
    }

    @Override
    public String apply(final ShipmentId shipmentId) {
        return shipmentIdentificationPort.findTrackingNumber(shipmentId)
                .map(TrackingNumber::value)
                .orElse(null);
    }
}
