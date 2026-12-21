package com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto;

public record ReturnPickupLookupRequestDto(String trackingNumber, String returnToken, String deviceId) {
}
