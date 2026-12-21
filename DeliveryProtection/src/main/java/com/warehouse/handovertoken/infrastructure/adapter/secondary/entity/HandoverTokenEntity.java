package com.warehouse.handovertoken.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;

import jakarta.persistence.*;

@Entity
@Table(name = "handover_tokens")
public class HandoverTokenEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "handover_token_id"))
    private HandoverTokenId handoverTokenId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "request_id", nullable = false))
    private HandoverTokenRequestId requestId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id", nullable = false))
    private ShipmentId shipmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_id", nullable = false))
    private OperatorId operatorId;

    @Column(name = "token_digest", nullable = false)
    private String tokenDigest;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private HandoverTokenStatus status;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revocation_reason")
    private RevocationReason revocationReason;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "redeemed_by"))
    private UserId redeemedBy;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected HandoverTokenEntity() {
    }

    public HandoverTokenEntity(final HandoverTokenState state) {
        this.handoverTokenId = state.handoverTokenId();
        this.requestId = state.requestId();
        this.shipmentId = state.shipmentId();
        this.operatorId = state.operatorId();
        this.tokenDigest = state.tokenDigest();
        this.status = state.status();
        this.failedAttempts = state.failedAttempts();
        this.requestedAt = state.requestedAt();
        this.expiresAt = state.expiresAt();
        this.createdAt = state.createdAt();
        this.updatedAt = state.updatedAt();
        this.consumedAt = state.consumedAt();
        this.revokedAt = state.revokedAt();
        this.lockedAt = state.lockedAt();
        this.revocationReason = state.revocationReason();
        this.redeemedBy = state.redeemedBy();
        this.version = state.version();
    }

    public HandoverTokenState toState() {
        return new HandoverTokenState(handoverTokenId, requestId, shipmentId, operatorId, tokenDigest, status,
                failedAttempts, requestedAt, expiresAt, createdAt, updatedAt, consumedAt, revokedAt, lockedAt,
                revocationReason, redeemedBy, version);
    }
}
