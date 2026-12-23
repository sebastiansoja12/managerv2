package com.warehouse.returning.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.ShipmentId;

public record ReturnRequestCodeState(ReturnRequestCodeId returnRequestCodeId,
                                     ShipmentId shipmentId,
                                     TenantId operatorId,
                                     ReturnRequestCodeValue value,
                                     String email,
                                     Instant createdAt,
                                     Instant expiresAt,
                                     int failedAttempts,
                                     Instant usedAt) {
}
