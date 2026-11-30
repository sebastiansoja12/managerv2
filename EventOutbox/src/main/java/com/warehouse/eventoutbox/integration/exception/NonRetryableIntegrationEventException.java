package com.warehouse.eventoutbox.integration.exception;

/**
 * Thrown by an integration event listener when retrying cannot help (invalid data, violated invariant).
 * The event goes straight to the group's dead letter topic.
 */
public class NonRetryableIntegrationEventException extends RuntimeException {

    public NonRetryableIntegrationEventException(final String message) {
        super(message);
    }

    public NonRetryableIntegrationEventException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
