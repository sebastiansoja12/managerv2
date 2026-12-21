package com.warehouse.returning.infrastructure.adapter.primary.api;

public record ReturnLookupRequestApi(Long shipmentId, String returnToken, String deviceId) {

    @Override
    public String toString() {
        return "ReturnLookupRequestApi[shipmentId=" + shipmentId + ", returnToken=******, deviceId=" + deviceId + "]";
    }
}
