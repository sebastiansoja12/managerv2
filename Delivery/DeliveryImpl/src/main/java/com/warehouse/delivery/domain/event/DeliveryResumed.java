package com.warehouse.delivery.domain.event;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

import java.time.Instant;

public class DeliveryResumed implements DeliveryEvent {

    private final DeliverySnapshot snapshot;

    private final DeliveryId consolidatedDeliveryId;

    private final Instant timestamp;

    public DeliveryResumed(final DeliverySnapshot snapshot, final DeliveryId consolidatedDeliveryId,
                           final Instant timestamp) {
        this.snapshot = snapshot;
        this.consolidatedDeliveryId = consolidatedDeliveryId;
        this.timestamp = timestamp;
    }

    @Override
    public DeliverySnapshot getSnapshot() {
        return this.snapshot;
    }

    public DeliveryId getConsolidatedDeliveryId() {
        return this.consolidatedDeliveryId;
    }

    @Override
    public Instant getTimestamp() {
        return this.timestamp;
    }
}
