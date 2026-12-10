package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ShipmentRejected;

public final class ProcessShipmentRejected extends ProcessChanged {

    private final ShipmentRejected shipmentRejected;

    public ProcessShipmentRejected(final ProcessLogSnapshot snapshot,
                                   final ShipmentRejected shipmentRejected,
                                   final Instant timestamp) {
        super(snapshot, timestamp);
        this.shipmentRejected = shipmentRejected;
    }

    public ShipmentRejected getShipmentRejected() {
        return shipmentRejected;
    }
}
