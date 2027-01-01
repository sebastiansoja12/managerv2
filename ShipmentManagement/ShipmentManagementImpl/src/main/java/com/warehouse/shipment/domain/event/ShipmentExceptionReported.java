package com.warehouse.shipment.domain.event;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;

public class ShipmentExceptionReported implements ShipmentEvent {

    private final ShipmentSnapshot snapshot;

    private final ShipmentExceptionType exceptionType;

    private final Instant timestamp;

    public ShipmentExceptionReported(final ShipmentSnapshot snapshot,
                                     final ShipmentExceptionType exceptionType,
                                     final Instant timestamp) {
        this.snapshot = snapshot;
        this.exceptionType = exceptionType;
        this.timestamp = timestamp;
    }

    @Override
    public ShipmentSnapshot getSnapshot() {
        return snapshot;
    }

    public ShipmentExceptionType getExceptionType() {
        return exceptionType;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
