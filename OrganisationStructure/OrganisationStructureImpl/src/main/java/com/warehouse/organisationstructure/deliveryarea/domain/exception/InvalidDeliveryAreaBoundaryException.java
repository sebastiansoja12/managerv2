package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class InvalidDeliveryAreaBoundaryException extends DeliveryAreaException {

    public InvalidDeliveryAreaBoundaryException(final String detail) {
        super(400, ProblemCode.INVALID_BOUNDARY, detail);
    }
}
