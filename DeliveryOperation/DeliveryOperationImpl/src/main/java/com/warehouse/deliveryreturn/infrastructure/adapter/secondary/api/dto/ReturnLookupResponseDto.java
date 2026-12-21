package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

public record ReturnLookupResponseDto(Long shipmentId, Long returnShipmentId, Long returnPackageId) {
}
