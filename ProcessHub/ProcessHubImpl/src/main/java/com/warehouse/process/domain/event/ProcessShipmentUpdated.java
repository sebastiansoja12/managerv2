package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public final class ProcessShipmentUpdated extends ProcessChanged {

    private final ShipmentUpdated shipmentUpdated;

    public ProcessShipmentUpdated(final ProcessLogSnapshot snapshot,
                                  final ShipmentUpdated shipmentUpdated,
                                  final Instant timestamp) {
        super(snapshot, timestamp);
        this.shipmentUpdated = shipmentUpdated;
    }

    public ShipmentUpdated getShipmentUpdated() {
        return shipmentUpdated;
    }
}
