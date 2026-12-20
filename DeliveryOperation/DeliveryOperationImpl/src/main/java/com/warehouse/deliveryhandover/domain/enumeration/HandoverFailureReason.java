package com.warehouse.deliveryhandover.domain.enumeration;

public enum HandoverFailureReason {
    MISSING_TRACKING_NUMBER("Tracking number is required"),
    SCAN_REQUIRED("Shipment must be scanned at delivery"),
    REQUEST_REJECTED("Shipment was not handed over because another shipment in the request was rejected"),
    MISSING_SIGNATURE("Recipient signature is required"),
    MISSING_RECIPIENT_NAME("Recipient name is required when the recipient signs"),
    SHIPMENT_NOT_FOUND("Shipment not found"),
    MISSING_SIGNATURE_WITHOUT_CODE("Recipient signature is required because the handover code could not be verified"),
    CODE_REQUIRED("Handover code is required"),
    CODE_INVALID("Handover code is invalid"),
    CODE_EXPIRED("Handover code has expired"),
    CODE_LOCKED("Handover code is locked after too many attempts"),
    CODE_NOT_CHECKED("Handover code could not be checked, try again"),
    MISSING_PROOF_OF_DELIVERY("Recipient signature or handover code is required"),
    NEIGHBOUR_DELIVERY_NOT_ALLOWED("Operator does not allow handing shipments over to a neighbour"),
    SAFE_PLACE_DELIVERY_NOT_ALLOWED("Operator does not allow leaving shipments in a safe place"),
    MISSING_NEIGHBOUR_SIGNATURE("Neighbour signature is required"),
    MISSING_SAFE_PLACE_DESCRIPTION("Describe the safe place where the shipment was left");

    private final String message;

    HandoverFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
