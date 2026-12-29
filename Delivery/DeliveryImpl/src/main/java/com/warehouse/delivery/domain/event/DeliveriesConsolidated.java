package com.warehouse.delivery.domain.event;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

import java.time.Instant;
import java.util.List;

public class DeliveriesConsolidated implements DeliveryEvent {

    private final DeliverySnapshot snapshot;

    private final List<DeliveryId> consolidatedDeliveryIds;

    private final Instant timestamp;

    public DeliveriesConsolidated(final DeliverySnapshot snapshot, final List<DeliveryId> consolidatedDeliveryIds,
                                  final Instant timestamp) {
        this.snapshot = snapshot;
        this.consolidatedDeliveryIds = consolidatedDeliveryIds;
        this.timestamp = timestamp;
    }

    @Override
    public DeliverySnapshot getSnapshot() {
        return this.snapshot;
    }

    public List<DeliveryId> getConsolidatedDeliveryIds() {
        return this.consolidatedDeliveryIds;
    }

    @Override
    public Instant getTimestamp() {
        return this.timestamp;
    }
}
