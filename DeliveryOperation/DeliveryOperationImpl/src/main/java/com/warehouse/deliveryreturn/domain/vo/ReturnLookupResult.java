package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;

public record ReturnLookupResult(ShipmentId shipmentId, ShipmentId returnShipmentId) {
}
