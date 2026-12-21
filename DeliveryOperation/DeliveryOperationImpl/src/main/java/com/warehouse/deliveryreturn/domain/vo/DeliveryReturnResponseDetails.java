package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;

public record DeliveryReturnResponseDetails(ReturnItemDetails details, ShipmentId shipmentId, ShipmentReturnResult returnResult) {
}
