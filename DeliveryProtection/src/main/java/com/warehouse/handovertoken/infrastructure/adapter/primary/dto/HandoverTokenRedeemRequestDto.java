package com.warehouse.handovertoken.infrastructure.adapter.primary.dto;

public record HandoverTokenRedeemRequestDto(ShipmentIdDto shipmentId, String code) {

    @Override
    public String toString() {
        return "HandoverTokenRedeemRequestDto[shipmentId=" + shipmentId + ", code=******]";
    }
}
