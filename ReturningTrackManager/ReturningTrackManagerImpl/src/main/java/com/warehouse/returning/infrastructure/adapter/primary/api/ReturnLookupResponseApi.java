package com.warehouse.returning.infrastructure.adapter.primary.api;

public record ReturnLookupResponseApi(Long shipmentId, Long returnShipmentId, Long returnPackageId) {
}
