package com.warehouse.deliverycollect.domain.enumeration;

public enum CollectFailureReason {
    SCAN_REQUIRED("Shipment must be scanned at pickup"),
    REQUEST_REJECTED("Shipment was not collected because another shipment in the request was rejected");

    private final String message;

    CollectFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
