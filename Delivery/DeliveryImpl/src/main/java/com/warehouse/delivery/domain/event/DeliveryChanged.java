package com.warehouse.delivery.domain.event;

import java.time.Instant;
import java.util.Objects;

import com.warehouse.delivery.domain.event.DeliveryEvent;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public abstract class DeliveryChanged implements DeliveryEvent {

    private final DeliverySnapshot snapshot;

    private final Instant timestamp;

    protected DeliveryChanged(final DeliverySnapshot snapshot, final Instant timestamp) {
        this.snapshot = Objects.requireNonNull(snapshot, "Delivery snapshot cannot be null");
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp cannot be null");
    }

    @Override
    public DeliverySnapshot getSnapshot() {
        return this.snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return this.timestamp;
    }
}
