package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class InvalidDeliveryAreaNameException extends DeliveryAreaException {

    public InvalidDeliveryAreaNameException(final int maxLength) {
        super(400, ProblemCode.INVALID_NAME, "Delivery area name must have 1-" + maxLength + " characters");
    }
}
