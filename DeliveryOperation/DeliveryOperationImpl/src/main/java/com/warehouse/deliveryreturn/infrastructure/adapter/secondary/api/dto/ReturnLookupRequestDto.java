package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

public record ReturnLookupRequestDto(Long shipmentId, String returnToken, String deviceId) {
}
