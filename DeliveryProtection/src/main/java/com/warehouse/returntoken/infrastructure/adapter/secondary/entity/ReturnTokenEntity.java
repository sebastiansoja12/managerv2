package com.warehouse.returntoken.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.vo.ReturnTokenState;

import jakarta.persistence.*;

@Entity
@Table(name = "return_tokens")
public class ReturnTokenEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "return_token_id"))
    private ReturnTokenId returnTokenId;

    @Column(name = "token_digest", nullable = false)
    private String tokenDigest;

    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @AttributeOverride(name = "value", column = @Column(name = "operator_id"))
    private OperatorId operatorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReturnTokenStatus status;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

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

    @AttributeOverride(name = "value", column = @Column(name = "issued_by"))
    private UserId issuedBy;

    @AttributeOverride(name = "value", column = @Column(name = "redeemed_by"))
    private UserId redeemedBy;

    @AttributeOverride(name = "value", column = @Column(name = "revoked_by"))
    private UserId revokedBy;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected ReturnTokenEntity() {
    }

    public ReturnTokenEntity(final ReturnTokenState state) {
        this.returnTokenId = state.returnTokenId();
        this.tokenDigest = state.tokenDigest();
        this.shipmentId = state.shipmentId();
        this.departmentId = state.departmentId();
        this.operatorId = state.operatorId();
        this.status = state.status();
        this.failedAttempts = state.failedAttempts();
        this.expiresAt = state.expiresAt();
        this.createdAt = state.createdAt();
        this.updatedAt = state.updatedAt();
        this.consumedAt = state.consumedAt();
        this.revokedAt = state.revokedAt();
        this.lockedAt = state.lockedAt();
        this.revocationReason = state.revocationReason();
        this.issuedBy = state.issuedBy();
        this.redeemedBy = state.redeemedBy();
        this.revokedBy = state.revokedBy();
        this.version = state.version();
    }

    public ReturnTokenState toState() {
        return new ReturnTokenState(returnTokenId, tokenDigest, shipmentId, departmentId, operatorId, status,
                failedAttempts, expiresAt, createdAt, updatedAt, consumedAt, revokedAt, lockedAt, revocationReason,
                issuedBy, redeemedBy, revokedBy, version);
    }
}
