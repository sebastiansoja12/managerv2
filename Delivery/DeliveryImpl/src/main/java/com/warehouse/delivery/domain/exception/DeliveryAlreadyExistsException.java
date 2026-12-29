package com.warehouse.delivery.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DeliveryAlreadyExistsException extends ProblemDetailsException {

    public DeliveryAlreadyExistsException(final String message) {
        super(ProblemCode.DELIVERY_ALREADY_EXISTS, 409, message);
    }
}
