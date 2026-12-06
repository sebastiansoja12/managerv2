package com.warehouse.returning.domain.vo;

import java.time.Instant;

public record IssuedReturnToken(ShipmentId shipmentId, ReturnToken returnToken, Instant expiresAt) {
}
