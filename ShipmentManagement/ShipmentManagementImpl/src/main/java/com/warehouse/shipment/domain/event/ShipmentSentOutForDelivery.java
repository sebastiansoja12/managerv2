package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentSentOutForDelivery extends ShipmentStatusChanged implements ShipmentEvent {
    public ShipmentSentOutForDelivery(final ShipmentSnapshot previousSnapshot,
                                      final ShipmentSnapshot snapshot,
                                      final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
    }
}
