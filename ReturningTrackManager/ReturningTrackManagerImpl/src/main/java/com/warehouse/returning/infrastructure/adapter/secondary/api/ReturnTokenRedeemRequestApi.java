package com.warehouse.returning.infrastructure.adapter.secondary.api;

public record ReturnTokenRedeemRequestApi(ShipmentIdApi shipmentId, String token) {

    @Override
    public String toString() {
        return "ReturnTokenRedeemRequestApi[shipmentId=" + shipmentId + ", token=******]";
    }
}
