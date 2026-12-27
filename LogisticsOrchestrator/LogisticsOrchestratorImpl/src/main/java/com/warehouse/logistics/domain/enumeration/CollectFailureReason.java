package com.warehouse.logistics.domain.enumeration;

public enum CollectFailureReason {
    COURIER_NOT_REGISTERED("Current user is not registered as a courier"),
    MISSING_TRACKING_NUMBER("Tracking number is required"),
    ASSIGNED_TO_ANOTHER_COURIER("Shipment is assigned to another courier");

    private final String message;

    CollectFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
