package com.warehouse.delivery.domain.event;

import java.time.Instant;

import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public final class DeliveryCanceled extends DeliveryChanged {

    public DeliveryCanceled(final DeliverySnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
