package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;

public record ReturnShipmentIdentity(ShipmentId shipmentId, ShipmentId returnShipmentId) {
}
