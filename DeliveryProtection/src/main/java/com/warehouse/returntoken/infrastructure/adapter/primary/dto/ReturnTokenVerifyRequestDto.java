package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

public record ReturnTokenVerifyRequestDto(ShipmentIdDto shipmentId, String token) {
}
