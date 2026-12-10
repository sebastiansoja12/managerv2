package com.warehouse.logisticsdelivery.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DeliveryStepNotFoundException extends ProblemDetailsException {

    public DeliveryStepNotFoundException(final String message) {
        super(ProblemCode.DELIVERY_STEP_NOT_FOUND, 404, message);
    }
}
