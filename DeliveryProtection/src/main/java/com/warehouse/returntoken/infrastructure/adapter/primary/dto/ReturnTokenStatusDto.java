package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.time.Instant;

public record ReturnTokenStatusDto(ShipmentIdDto shipmentId, String status, Instant expiresAt) {
}
