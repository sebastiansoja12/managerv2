package com.warehouse.logistics.domain.enumeration;

public enum CollectFailureReason {
    MISSING_TRACKING_NUMBER("Tracking number is required");

    private final String message;

    CollectFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
