package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

public record ReturnTokenVerifyRequestDto(ShipmentIdDto shipmentId, String token) {

    @Override
    public String toString() {
        return "ReturnTokenVerifyRequestDto[shipmentId=" + shipmentId + ", token=******]";
    }
}
