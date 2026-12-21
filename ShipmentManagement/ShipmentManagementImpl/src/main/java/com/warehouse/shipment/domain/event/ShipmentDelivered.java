package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentDelivered extends ShipmentStatusChanged implements ShipmentEvent {
    private final HandoverReceipt handoverReceipt;

    public ShipmentDelivered(final ShipmentSnapshot snapshot, final Instant timestamp) {
        this(snapshot, null, timestamp);
    }

    public ShipmentDelivered(final ShipmentSnapshot snapshot, final HandoverReceipt handoverReceipt,
                             final Instant timestamp) {
        super(snapshot, timestamp);
        this.handoverReceipt = handoverReceipt;
    }

    public HandoverReceipt getHandoverReceipt() {
        return handoverReceipt;
    }
}
