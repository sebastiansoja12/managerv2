package com.warehouse.auth.domain.exception;

public class UserDeletedException extends RuntimeException {
    public UserDeletedException(final String msg) {
        super(msg);
    }
}
