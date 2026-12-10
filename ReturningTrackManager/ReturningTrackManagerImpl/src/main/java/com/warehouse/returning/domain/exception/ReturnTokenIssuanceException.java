package com.warehouse.returning.domain.exception;

public class ReturnTokenIssuanceException extends RuntimeException {

    public ReturnTokenIssuanceException(final String message) {
        super(message);
    }

    public ReturnTokenIssuanceException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
