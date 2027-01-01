package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.identificator.SignatureId;

public record RecipientSignatureDto(DeliveryTargetDto target,
                                    SignatureId signatureId,
                                    String signerName,
                                    String signature) {
}
