package com.warehouse.shipment.application.port.primary.command;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.domain.vo.HandoverReceipt;

public record ShipmentHandoverCommand(TrackingNumber trackingNumber, SignatureId signatureId,
                                      HandoverReceipt handoverReceipt) {
}
