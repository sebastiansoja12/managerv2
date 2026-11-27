package com.warehouse.logistics.domain.exception;

public class ShipmentNotAssignedToCourierException extends RuntimeException {
    public ShipmentNotAssignedToCourierException(final String message) {
        super(message);
    }
}
