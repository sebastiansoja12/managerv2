package com.warehouse.shipment.domain.event;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;

public class ShipmentIncidentClosed extends ShipmentChanged implements ShipmentEvent {

    public ShipmentIncidentClosed(final ShipmentSnapshot previousSnapshot,
                              final ShipmentSnapshot snapshot,
                              final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
    }
}
