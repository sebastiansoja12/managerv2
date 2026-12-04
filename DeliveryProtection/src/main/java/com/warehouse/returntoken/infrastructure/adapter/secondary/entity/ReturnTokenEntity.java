package com.warehouse.returntoken.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.model.ReturnToken;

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

    public ReturnTokenEntity(final ReturnToken returnToken) {
        this.returnTokenId = returnToken.getReturnTokenId();
        this.tokenDigest = returnToken.getTokenDigest();
        this.shipmentId = returnToken.getShipmentId();
        this.departmentId = returnToken.getDepartmentId();
        this.operatorId = returnToken.getOperatorId();
        this.status = returnToken.getStatus();
        this.failedAttempts = returnToken.getFailedAttempts();
        this.expiresAt = returnToken.getExpiresAt();
        this.createdAt = returnToken.getCreatedAt();
        this.updatedAt = returnToken.getUpdatedAt();
        this.consumedAt = returnToken.getConsumedAt();
        this.revokedAt = returnToken.getRevokedAt();
        this.lockedAt = returnToken.getLockedAt();
        this.revocationReason = returnToken.getRevocationReason();
        this.issuedBy = returnToken.getIssuedBy();
        this.redeemedBy = returnToken.getRedeemedBy();
        this.revokedBy = returnToken.getRevokedBy();
        this.version = returnToken.getVersion();
    }

    public ReturnToken toDomain() {
        return new ReturnToken(returnTokenId, tokenDigest, shipmentId, departmentId, operatorId, status,
                failedAttempts, expiresAt, createdAt, updatedAt, consumedAt, revokedAt, lockedAt, revocationReason,
                issuedBy, redeemedBy, revokedBy, version);
    }
}
