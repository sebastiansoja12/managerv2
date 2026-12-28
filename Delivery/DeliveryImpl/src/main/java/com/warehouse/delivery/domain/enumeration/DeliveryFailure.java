package com.warehouse.delivery.domain.enumeration;

public enum DeliveryFailure {
    NOT_ACTIVE("Finished delivery cannot be changed"),
    CLOSED("Closed delivery cannot be canceled"),
    COURIER_REQUIRED("Courier is required"),
    CANCEL_REASON_REQUIRED("Cancel reason is required"),
    ATTEMPT_RESULT_REQUIRED("Result of a failed attempt is required"),
    NOT_A_FAILED_ATTEMPT("Only the result of a failed attempt can be corrected"),
    NOT_DELIVERED("Signature can be attached only to a delivered step"),
    SIGNATURE_REQUIRED("Recipient signature is required for this delivery");

    private final String message;

    DeliveryFailure(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
