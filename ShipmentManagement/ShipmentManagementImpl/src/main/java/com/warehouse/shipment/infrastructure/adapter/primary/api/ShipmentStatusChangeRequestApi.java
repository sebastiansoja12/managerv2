package com.warehouse.shipment.infrastructure.adapter.primary.api;

public record ShipmentStatusChangeRequestApi(ShipmentStatusDto shipmentStatus, String deliveringSupplierCode) {
}
