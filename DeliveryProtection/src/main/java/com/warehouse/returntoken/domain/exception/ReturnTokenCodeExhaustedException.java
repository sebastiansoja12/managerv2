package com.warehouse.returntoken.domain.exception;

public class ReturnTokenCodeExhaustedException extends RuntimeException {
    public ReturnTokenCodeExhaustedException(final String message) {
        super(message);
    }
}
