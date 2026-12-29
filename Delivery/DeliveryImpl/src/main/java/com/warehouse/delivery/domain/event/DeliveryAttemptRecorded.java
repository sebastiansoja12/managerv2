package com.warehouse.delivery.domain.event;

import java.time.Instant;

import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public final class DeliveryAttemptRecorded extends DeliveryChanged {

    public DeliveryAttemptRecorded(final DeliverySnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
