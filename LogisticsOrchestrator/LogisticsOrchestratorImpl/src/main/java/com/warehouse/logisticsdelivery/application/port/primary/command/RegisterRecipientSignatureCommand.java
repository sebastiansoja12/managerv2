package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;

public record RegisterRecipientSignatureCommand(ShipmentId shipmentId,
                                                SignatureId signatureId,
                                                String signerName,
                                                String signature) {

    public boolean signed() {
        return signatureId != null;
    }
}
