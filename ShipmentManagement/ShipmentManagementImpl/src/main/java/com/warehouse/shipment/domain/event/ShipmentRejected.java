package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentRejected implements ShipmentEvent {

    private final ShipmentSnapshot snapshot;

    private final String rejectReason;

    private final Instant timestamp;

    public ShipmentRejected(final ShipmentSnapshot snapshot, final String rejectReason, final Instant timestamp) {
        this.snapshot = snapshot;
        this.rejectReason = rejectReason;
        this.timestamp = timestamp;
    }

    @Override
    public ShipmentSnapshot getSnapshot() {
        return snapshot;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
