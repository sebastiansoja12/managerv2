package com.warehouse.platformadministration.domain.exception;

public class InvalidSystemVariableValueException extends IllegalArgumentException {

    public InvalidSystemVariableValueException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
