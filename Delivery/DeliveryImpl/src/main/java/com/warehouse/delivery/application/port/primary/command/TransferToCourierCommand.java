package com.warehouse.delivery.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;

public record TransferToCourierCommand(List<DeliveryId> deliveryIds,
                                       SupplierId currentSupplierId,
                                       DeliveryCarrier nextCarrier) {
}
