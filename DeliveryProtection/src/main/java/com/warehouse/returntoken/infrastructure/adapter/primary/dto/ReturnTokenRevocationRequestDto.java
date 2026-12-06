package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.util.List;

public record ReturnTokenRevocationRequestDto(List<ShipmentIdDto> shipmentIds) {
}
