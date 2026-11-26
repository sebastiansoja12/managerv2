package com.warehouse.billing.customer.domain.event;

import com.warehouse.billing.customer.domain.vo.BillingCustomerSnapshot;

import java.time.Instant;

public final class BillingCustomerUnblocked extends BillingCustomerChanged {

    public BillingCustomerUnblocked(final BillingCustomerSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
