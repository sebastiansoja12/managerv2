package com.warehouse.deliveryreturn.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;

public record ReturnPickupResult(ShipmentId returnShipmentId, ReturnLabel label) {
}
