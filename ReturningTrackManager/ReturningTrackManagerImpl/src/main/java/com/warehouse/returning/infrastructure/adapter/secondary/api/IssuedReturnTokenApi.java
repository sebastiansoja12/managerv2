package com.warehouse.returning.infrastructure.adapter.secondary.api;

import java.time.Instant;

public record IssuedReturnTokenApi(String token, ShipmentIdApi shipmentId, Instant expiresAt) {

    @Override
    public String toString() {
        return "IssuedReturnTokenApi[token=******, shipmentId=" + shipmentId + ", expiresAt=" + expiresAt + "]";
    }
}
