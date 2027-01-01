package com.warehouse.delivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;

public record AssignAwaitingCourierCommand(DeliveryId deliveryId, Long version, DeliveryCarrier carrier) {
}
