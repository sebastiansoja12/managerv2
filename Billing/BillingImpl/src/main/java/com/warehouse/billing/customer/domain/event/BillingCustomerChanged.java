package com.warehouse.billing.customer.domain.event;

import com.warehouse.billing.customer.domain.vo.BillingCustomerSnapshot;
import com.warehouse.eventoutbox.domain.model.DomainEvent;

import java.time.Instant;

public abstract class BillingCustomerChanged implements DomainEvent {

    private final BillingCustomerSnapshot snapshot;

    private final Instant timestamp;

    protected BillingCustomerChanged(final BillingCustomerSnapshot snapshot, final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    public BillingCustomerSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
