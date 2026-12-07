package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class DeliveryAreaGenerationException extends DeliveryAreaException {

    public DeliveryAreaGenerationException(final String detail) {
        super(422, ProblemCode.GENERATION_FAILED, detail);
    }
}
