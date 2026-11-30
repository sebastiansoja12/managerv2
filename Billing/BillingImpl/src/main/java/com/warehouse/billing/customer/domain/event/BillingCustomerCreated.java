package com.warehouse.billing.customer.domain.event;

import com.warehouse.billing.customer.domain.vo.BillingCustomerSnapshot;

import java.time.Instant;

public final class BillingCustomerCreated extends BillingCustomerChanged {

    public BillingCustomerCreated(final BillingCustomerSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
