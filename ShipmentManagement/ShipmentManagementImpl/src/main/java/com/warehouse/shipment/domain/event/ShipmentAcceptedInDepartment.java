package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentAcceptedInDepartment extends ShipmentStatusChanged implements ShipmentEvent {
    public ShipmentAcceptedInDepartment(final ShipmentSnapshot previousSnapshot,
                                        final ShipmentSnapshot snapshot,
                                        final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
    }
}
