package com.warehouse.billing.pricing.domain.event;

import com.warehouse.billing.pricing.domain.vo.PriceListSnapshot;
import com.warehouse.eventoutbox.domain.model.DomainEvent;

import java.time.Instant;

public class PriceListReplaced implements DomainEvent {

    private final PriceListSnapshot snapshot;

    private final Instant timestamp;

    public PriceListReplaced(final PriceListSnapshot snapshot, final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    public PriceListSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
