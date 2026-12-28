package com.warehouse.delivery.domain.event;

import java.time.Instant;

import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public final class DeliveryModified extends DeliveryChanged {

    public DeliveryModified(final DeliverySnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
