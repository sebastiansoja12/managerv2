package com.warehouse.delivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public record RegisterRecipientSignatureCommand(DeliveryTarget target,
                                                SignatureId signatureId,
                                                String signerName,
                                                String signature) {

    public boolean signed() {
        return signatureId != null;
    }
}
