package com.warehouse.returning.infrastructure.adapter.secondary.api;

import java.util.List;

public record ReturnTokenRevocationRequestApi(List<ShipmentIdApi> shipmentIds) {
}
