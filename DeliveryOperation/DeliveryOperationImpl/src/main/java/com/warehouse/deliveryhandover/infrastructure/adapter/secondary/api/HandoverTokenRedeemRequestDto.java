package com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api;

public record HandoverTokenRedeemRequestDto(ShipmentIdDto shipmentId, String code) {

    public record ShipmentIdDto(Long value) {
    }

    @Override
    public String toString() {
        return "HandoverTokenRedeemRequestDto[shipmentId=" + shipmentId + ", code=******]";
    }
}
