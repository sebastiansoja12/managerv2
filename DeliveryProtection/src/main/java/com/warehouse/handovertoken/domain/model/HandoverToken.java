package com.warehouse.handovertoken.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.exception.HandoverTokenRedemptionException;
import com.warehouse.handovertoken.domain.vo.HandoverTokenSnapshot;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;

public class HandoverToken {

    private final HandoverTokenId handoverTokenId;
    private final HandoverTokenRequestId requestId;
    private final ShipmentId shipmentId;
    private final OperatorId operatorId;
    private final String tokenDigest;
    private HandoverTokenStatus status;
    private int failedAttempts;
    private final Instant requestedAt;
    private final Instant expiresAt;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant consumedAt;
    private Instant revokedAt;
    private Instant lockedAt;
    private RevocationReason revocationReason;
    private UserId redeemedBy;
    private final Long version;

    private HandoverToken(final HandoverTokenState state) {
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

    static HandoverToken issue(final HandoverTokenRequestId requestId,
                               final ShipmentId shipmentId,
                               final OperatorId operatorId,
                               final String tokenDigest,
                               final Instant requestedAt,
                               final Instant expiresAt,
                               final Instant issuedAt) {
        return new HandoverToken(new HandoverTokenState(HandoverTokenId.nextId(), requestId, shipmentId, operatorId,
                tokenDigest, HandoverTokenStatus.ISSUED, 0, requestedAt, expiresAt, issuedAt, issuedAt, null, null,
                null, null, null, null));
    }

    public static HandoverToken rehydrate(final HandoverTokenState state) {
        return new HandoverToken(state);
    }

    public HandoverTokenVerification verify(final String codeDigest, final Instant now) {
        if (HandoverTokenStatus.LOCKED.equals(status)) {
            return HandoverTokenVerification.LOCKED;
        }
        if (HandoverTokenStatus.REVOKED.equals(status) || !matches(codeDigest)) {
            return HandoverTokenVerification.INVALID;
        }
        if (HandoverTokenStatus.ISSUED.equals(status) && !now.isBefore(expiresAt)) {
            return HandoverTokenVerification.EXPIRED;
        }
        return HandoverTokenVerification.CONFIRMED;
    }

    public void redeem(final String codeDigest, final Instant now, final UserId redeemedBy) {
        final HandoverTokenVerification verification = verify(codeDigest, now);
        if (!HandoverTokenVerification.CONFIRMED.equals(verification)) {
            throw new HandoverTokenRedemptionException(verification);
        }
        if (!HandoverTokenStatus.ISSUED.equals(status)) {
            return;
        }
        this.status = HandoverTokenStatus.CONSUMED;
        this.consumedAt = now;
        this.redeemedBy = redeemedBy;
        this.updatedAt = now;
    }

    public void registerFailedAttempt(final Instant now, final int maxFailedAttempts) {
        if (!HandoverTokenStatus.ISSUED.equals(status)) {
            return;
        }
        this.failedAttempts++;
        this.updatedAt = now;
        if (failedAttempts >= maxFailedAttempts) {
            this.status = HandoverTokenStatus.LOCKED;
            this.lockedAt = now;
        }
    }

    public void revoke(final Instant now, final RevocationReason revocationReason) {
        if (!HandoverTokenStatus.ISSUED.equals(status)) {
            return;
        }
        this.status = HandoverTokenStatus.REVOKED;
        this.revokedAt = now;
        this.revocationReason = revocationReason;
        this.updatedAt = now;
    }

    public boolean isRevoked() {
        return HandoverTokenStatus.REVOKED.equals(status);
    }

    public HandoverTokenState state() {
        return new HandoverTokenState(handoverTokenId, requestId, shipmentId, operatorId, tokenDigest, status,
                failedAttempts, requestedAt, expiresAt, createdAt, updatedAt, consumedAt, revokedAt, lockedAt,
                revocationReason, redeemedBy, version);
    }

    public HandoverTokenSnapshot snapshot() {
        return new HandoverTokenSnapshot(handoverTokenId, requestId, shipmentId, operatorId, status, requestedAt,
                expiresAt, consumedAt, revokedAt, lockedAt, revocationReason, redeemedBy);
    }

    private boolean matches(final String codeDigest) {
        return codeDigest != null && MessageDigest.isEqual(
                tokenDigest.getBytes(StandardCharsets.UTF_8), codeDigest.getBytes(StandardCharsets.UTF_8));
    }

    public HandoverTokenId getHandoverTokenId() {
        return handoverTokenId;
    }

    public HandoverTokenRequestId getRequestId() {
        return requestId;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public String getTokenDigest() {
        return tokenDigest;
    }

    public HandoverTokenStatus getStatus() {
        return status;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getRequestedAt() {
        return requestedAt;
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

    public UserId getRedeemedBy() {
        return redeemedBy;
    }

    public Long getVersion() {
        return version;
    }
}
