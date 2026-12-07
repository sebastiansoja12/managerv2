package com.warehouse.logisticsdelivery.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DeliveryModificationException extends ProblemDetailsException {

    public DeliveryModificationException(final String message) {
        super(ProblemCode.DELIVERY_MODIFICATION, 409, message);
    }
}
