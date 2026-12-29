package com.warehouse.shipment.domain.event;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;

public class ShipmentReturnCanceled extends ShipmentStatusChanged implements ShipmentEvent {

    public ShipmentReturnCanceled(final ShipmentSnapshot previousSnapshot,
                                  final ShipmentSnapshot snapshot,
                                  final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
    }
}
