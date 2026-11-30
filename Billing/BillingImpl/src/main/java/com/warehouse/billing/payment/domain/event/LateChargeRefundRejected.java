package com.warehouse.billing.payment.domain.event;

import com.warehouse.billing.payment.domain.vo.PaymentSnapshot;
import com.warehouse.eventoutbox.domain.model.DomainEvent;

import java.time.Instant;

public class LateChargeRefundRejected implements DomainEvent {

    private final PaymentSnapshot snapshot;

    private final String failureReason;

    private final Instant timestamp;

    public LateChargeRefundRejected(final PaymentSnapshot snapshot, final String failureReason, final Instant timestamp) {
        this.snapshot = snapshot;
        this.failureReason = failureReason;
        this.timestamp = timestamp;
    }

    public PaymentSnapshot getSnapshot() {
        return snapshot;
    }

    public String getFailureReason() {
        return failureReason;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
