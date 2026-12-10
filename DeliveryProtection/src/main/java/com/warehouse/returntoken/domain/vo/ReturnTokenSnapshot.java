package com.warehouse.returntoken.domain.vo;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;

public record ReturnTokenSnapshot(
        ReturnTokenId returnTokenId,
        ShipmentId shipmentId,
        DepartmentId departmentId,
        OperatorId operatorId,
        ReturnTokenStatus status,
        Instant expiresAt,
        Instant createdAt,
        Instant consumedAt,
        Instant revokedAt,
        Instant lockedAt,
        RevocationReason revocationReason,
        UserId issuedBy,
        UserId redeemedBy,
        UserId revokedBy) {
}
