package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentHandedOver extends ShipmentStatusChanged implements ShipmentEvent {

    private final SignatureId signatureId;

    public ShipmentHandedOver(final ShipmentSnapshot previousSnapshot,
                              final ShipmentSnapshot snapshot,
                              final SignatureId signatureId,
                              final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
        this.signatureId = signatureId;
    }

    public SignatureId getSignatureId() {
        return signatureId;
    }
}
