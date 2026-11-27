package com.warehouse.shipment.infrastructure.adapter.primary.api;

public record ExternalShipmentCreateResponseApi(String externalId, String trackingNumber, String paymentPath) {
}
