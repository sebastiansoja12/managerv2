package com.warehouse.delivery.domain.exception;

public class DeliveryAlreadyExistsException extends RuntimeException {

    public DeliveryAlreadyExistsException(final String message) {
        super(message);
    }
}
