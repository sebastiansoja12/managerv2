package com.warehouse.returntoken.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Objects;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

public class ReturnToken {

    private final ReturnTokenId returnTokenId;
    private final String tokenDigest;
    private final ShipmentId shipmentId;
    private final DepartmentId departmentId;
    private final OperatorId operatorId;
    private ReturnTokenStatus status;
    private int failedAttempts;
    private final Instant expiresAt;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant consumedAt;
    private Instant revokedAt;
    private Instant lockedAt;
    private RevocationReason revocationReason;
    private final UserId issuedBy;
    private UserId redeemedBy;
    private UserId revokedBy;
    private final Long version;

    public ReturnToken(
            final ReturnTokenId returnTokenId,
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
            final Long version
    ) {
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

    public ReturnTokenVerification verify(final ShipmentId shipmentId, final String codeDigest, final Instant now) {
        if (!Objects.equals(this.shipmentId, shipmentId)) {
            return ReturnTokenVerification.INVALID;
        }
        if (ReturnTokenStatus.LOCKED.equals(status)) {
            return ReturnTokenVerification.LOCKED;
        }
        if (!matches(codeDigest)) {
            return ReturnTokenVerification.INVALID;
        }
        if (ReturnTokenStatus.CONSUMED.equals(status)) {
            return ReturnTokenVerification.CONSUMED;
        }
        if (ReturnTokenStatus.REVOKED.equals(status)) {
            return ReturnTokenVerification.REVOKED;
        }
        if (!now.isBefore(expiresAt)) {
            return ReturnTokenVerification.EXPIRED;
        }
        return ReturnTokenVerification.VALID;
    }

    public void redeem(final ShipmentId shipmentId, final String codeDigest, final Instant now,
                       final UserId redeemedBy) {
        final ReturnTokenVerification verification = verify(shipmentId, codeDigest, now);
        if (!ReturnTokenVerification.VALID.equals(verification)) {
            throw new ReturnTokenRedemptionException(verification);
        }
        this.status = ReturnTokenStatus.CONSUMED;
        this.consumedAt = now;
        this.redeemedBy = redeemedBy;
        this.updatedAt = now;
    }

    public void registerFailedAttempt(final Instant now, final int maxFailedAttempts) {
        if (!ReturnTokenStatus.ISSUED.equals(status)) {
            return;
        }
        this.failedAttempts++;
        this.updatedAt = now;
        if (failedAttempts >= maxFailedAttempts) {
            this.status = ReturnTokenStatus.LOCKED;
            this.lockedAt = now;
        }
    }

    public void revoke(final Instant now, final RevocationReason revocationReason, final UserId revokedBy) {
        if (!ReturnTokenStatus.ISSUED.equals(status)) {
            return;
        }
        this.status = ReturnTokenStatus.REVOKED;
        this.revokedAt = now;
        this.revocationReason = revocationReason;
        this.revokedBy = revokedBy;
        this.updatedAt = now;
    }

    public ReturnTokenSnapshot snapshot() {
        return new ReturnTokenSnapshot(returnTokenId, shipmentId, departmentId, operatorId, status, expiresAt,
                createdAt, consumedAt, revokedAt, lockedAt, revocationReason, issuedBy, redeemedBy, revokedBy);
    }

    private boolean matches(final String codeDigest) {
        return codeDigest != null && MessageDigest.isEqual(
                tokenDigest.getBytes(StandardCharsets.UTF_8), codeDigest.getBytes(StandardCharsets.UTF_8));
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
