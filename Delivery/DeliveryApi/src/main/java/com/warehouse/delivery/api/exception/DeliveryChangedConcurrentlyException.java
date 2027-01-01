package com.warehouse.delivery.api.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DeliveryChangedConcurrentlyException extends ProblemDetailsException {

    public DeliveryChangedConcurrentlyException(final String message) {
        super(ProblemCode.DELIVERY_MODIFICATION, 409, message);
    }
}
