package com.warehouse.returntoken.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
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
