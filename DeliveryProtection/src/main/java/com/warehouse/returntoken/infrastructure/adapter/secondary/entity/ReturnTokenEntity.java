package com.warehouse.returntoken.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;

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

    public ReturnTokenEntity(final ReturnTokenId returnTokenId,
                             final String tokenDigest,
                             final ShipmentId shipmentId,
                             final DepartmentId departmentId,
                             final OperatorId operatorId,
                             final ReturnTokenStatus status,
                             final int failedAttempts,
                             final Instant expiresAt,
                             final Instant createdAt,
                             final Instant updatedAt,
                             final Instant consumedAt,
                             final Instant revokedAt,
                             final Instant lockedAt,
                             final RevocationReason revocationReason,
                             final UserId issuedBy,
                             final UserId redeemedBy,
                             final UserId revokedBy,
                             final Long version) {
        this.returnTokenId = returnTokenId;
        this.tokenDigest = tokenDigest;
        this.shipmentId = shipmentId;
        this.departmentId = departmentId;
        this.operatorId = operatorId;
        this.status = status;
        this.failedAttempts = failedAttempts;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.consumedAt = consumedAt;
        this.revokedAt = revokedAt;
        this.lockedAt = lockedAt;
        this.revocationReason = revocationReason;
        this.issuedBy = issuedBy;
        this.redeemedBy = redeemedBy;
        this.revokedBy = revokedBy;
        this.version = version;
    }

    public ReturnTokenId getReturnTokenId() {
        return returnTokenId;
    }

    public String getTokenDigest() {
        return tokenDigest;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public ReturnTokenStatus getStatus() {
        return status;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public Instant getLockedAt() {
        return lockedAt;
    }

    public RevocationReason getRevocationReason() {
        return revocationReason;
    }

    public UserId getIssuedBy() {
        return issuedBy;
    }

    public UserId getRedeemedBy() {
        return redeemedBy;
    }

    public UserId getRevokedBy() {
        return revokedBy;
    }

    public Long getVersion() {
        return version;
    }
}
