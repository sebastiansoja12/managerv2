package com.warehouse.logisticsdelivery.api.dto;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;

public record RecipientSignatureRequestDto(ShipmentId shipmentId,
                                           SignatureId signatureId,
                                           String signerName,
                                           String signature) {
}
