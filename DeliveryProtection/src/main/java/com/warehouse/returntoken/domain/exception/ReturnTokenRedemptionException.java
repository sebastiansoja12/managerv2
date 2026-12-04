package com.warehouse.returntoken.domain.exception;

import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;

public class ReturnTokenRedemptionException extends RuntimeException {

    private final ReturnTokenVerification verification;

    public ReturnTokenRedemptionException(final ReturnTokenVerification verification) {
        super("Return token cannot be redeemed: " + verification);
        this.verification = verification;
    }

    public ReturnTokenVerification getVerification() {
        return verification;
    }
}
