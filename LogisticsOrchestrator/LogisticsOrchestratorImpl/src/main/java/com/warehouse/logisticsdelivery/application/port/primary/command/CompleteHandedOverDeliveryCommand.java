package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;

public record CompleteHandedOverDeliveryCommand(ShipmentId shipmentId, SignatureId signatureId,
                                                HandoverReceipt handoverReceipt) {
}
