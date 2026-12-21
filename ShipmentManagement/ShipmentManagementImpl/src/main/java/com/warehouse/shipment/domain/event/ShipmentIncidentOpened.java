package com.warehouse.shipment.domain.event;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;

public class ShipmentIncidentOpened extends ShipmentChanged implements ShipmentEvent {

    public ShipmentIncidentOpened(final ShipmentSnapshot previousSnapshot,
                              final ShipmentSnapshot snapshot,
                              final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
    }
}
