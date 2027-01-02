package com.warehouse.logistics.domain.enumeration;

public enum AcceptFailureReason {
    COURIER_NOT_FOUND("Courier code is unknown or inactive");

    private final String message;

    AcceptFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
