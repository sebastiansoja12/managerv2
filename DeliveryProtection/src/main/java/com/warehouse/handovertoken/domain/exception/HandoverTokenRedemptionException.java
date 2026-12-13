package com.warehouse.handovertoken.domain.exception;

import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;

public class HandoverTokenRedemptionException extends RuntimeException {

    private final HandoverTokenVerification verification;

    public HandoverTokenRedemptionException(final HandoverTokenVerification verification) {
        super("Handover token cannot be redeemed: " + verification);
        this.verification = verification;
    }

    public HandoverTokenVerification getVerification() {
        return verification;
    }
}
