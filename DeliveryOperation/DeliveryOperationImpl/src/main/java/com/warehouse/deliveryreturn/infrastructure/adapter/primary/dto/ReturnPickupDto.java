package com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto;

public record ReturnPickupDto(String originalTrackingNumber, ShipmentIdDto returnShipmentId,
                              String returnTrackingNumber, ReturnLabelDto label) {
}
