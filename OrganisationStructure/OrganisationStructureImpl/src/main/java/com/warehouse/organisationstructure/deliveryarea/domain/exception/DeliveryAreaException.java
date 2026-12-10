package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public abstract class DeliveryAreaException extends ProblemDetailsException {

    protected DeliveryAreaException(final int status, final ProblemCode code, final String detail) {
        super(code, status, detail);
    }
}
