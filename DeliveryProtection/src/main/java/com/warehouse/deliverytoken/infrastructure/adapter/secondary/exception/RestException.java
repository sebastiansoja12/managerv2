package com.warehouse.deliverytoken.infrastructure.adapter.secondary.exception;

public class RestException extends RuntimeException {

    private final int code;

    public RestException(final int code, final String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
