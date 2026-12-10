package com.warehouse.returning.infrastructure.adapter.secondary.api;

public record ReturnTokenLookupRequestApi(String token, String deviceId) {

    @Override
    public String toString() {
        return "ReturnTokenLookupRequestApi[token=******, deviceId=" + deviceId + "]";
    }
}
