package com.warehouse.shipment.infrastructure.dto;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentHandoverRequestDto(TrackingNumber trackingNumber, SignatureId signatureId,
                                         HandoverReceiptDto handoverReceipt) {
}
