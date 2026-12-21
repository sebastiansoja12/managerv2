package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentHandedOver extends ShipmentStatusChanged implements ShipmentEvent {

    private final SignatureId signatureId;

    private final HandoverReceipt handoverReceipt;

    public ShipmentHandedOver(final ShipmentSnapshot previousSnapshot,
                              final ShipmentSnapshot snapshot,
                              final SignatureId signatureId,
                              final HandoverReceipt handoverReceipt,
                              final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
        this.signatureId = signatureId;
        this.handoverReceipt = handoverReceipt;
    }

    public SignatureId getSignatureId() {
        return signatureId;
    }

    public HandoverReceipt getHandoverReceipt() {
        return handoverReceipt;
    }
}
