package com.warehouse.delivery.domain.enumeration;

public enum DeliveryFailure {
    ALREADY_EXISTS("Target already has a delivery"),
    NOT_ACTIVE("Finished delivery cannot be changed"),
    ROUTE_LOCKED("Route cannot be changed after pickup"),
    CLOSED("Closed delivery cannot be canceled"),
    COURIER_REQUIRED("Courier is required"),
    NOT_AWAITING_COURIER("Delivery is not awaiting a courier in its destination department"),
    CHANGED_CONCURRENTLY("Delivery was changed in the meantime"),
    CANCEL_REASON_REQUIRED("Cancel reason is required"),
    ATTEMPT_RESULT_REQUIRED("Result of a failed attempt is required"),
    NOT_A_FAILED_ATTEMPT("Only the result of a failed attempt can be corrected"),
    NOT_DELIVERED("Signature can be attached only to a delivered step"),
    SIGNATURE_REQUIRED("Recipient signature is required for this delivery"),
    SIGNATURE_CONTENT_REQUIRED("Recipient signature content is required"),
    PRECEDING_REQUEST_MISSING("Request preceding this one has not been handled yet");

    private final String message;

    DeliveryFailure(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
