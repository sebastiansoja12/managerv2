package com.warehouse.process.domain.enumeration;

public enum ProcessLogFailureReason {
    INVALID_FINISH_STATUS("Process can only finish with SUCCESS or FAILURE, got %s"),
    COMMUNICATION_LOG_NOT_FOUND("Communication log %s does not belong to process %s");

    private final String message;

    ProcessLogFailureReason(final String message) {
        this.message = message;
    }

    public String message(final Object... arguments) {
        return message.formatted(arguments);
    }
}
