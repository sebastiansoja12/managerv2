package com.warehouse.deliveryreturn.domain.exception;

import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;

public class ReturnPickupLookupException extends RuntimeException {

    private final ReturnPickupLookupFailure failure;

    public ReturnPickupLookupException(final ReturnPickupLookupFailure failure) {
        super(failure.name());
        this.failure = failure;
    }

    public ReturnPickupLookupFailure getFailure() {
        return failure;
    }
}
