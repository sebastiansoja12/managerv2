package com.warehouse.handovertoken.domain.vo;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;

public record HandoverTokenState(
        HandoverTokenId handoverTokenId,
        HandoverTokenRequestId requestId,
        ShipmentId shipmentId,
        OperatorId operatorId,
        String tokenDigest,
        HandoverTokenStatus status,
        int failedAttempts,
        Instant requestedAt,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt,
        Instant consumedAt,
        Instant revokedAt,
        Instant lockedAt,
        RevocationReason revocationReason,
        UserId redeemedBy,
        Long version) {
}
