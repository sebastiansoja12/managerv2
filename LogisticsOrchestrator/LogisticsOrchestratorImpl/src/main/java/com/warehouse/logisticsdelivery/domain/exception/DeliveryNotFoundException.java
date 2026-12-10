package com.warehouse.logisticsdelivery.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DeliveryNotFoundException extends ProblemDetailsException {

    public DeliveryNotFoundException(final String message) {
        super(ProblemCode.DELIVERY_NOT_FOUND, 404, message);
    }
}
