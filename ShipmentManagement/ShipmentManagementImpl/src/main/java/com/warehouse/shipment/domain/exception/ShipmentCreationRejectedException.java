package com.warehouse.shipment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;

public class ShipmentCreationRejectedException extends ProblemDetailsException {

    private static final int BAD_REQUEST = 400;

    public ShipmentCreationRejectedException(final ErrorCode errorCode) {
        super(ProblemCode.valueOf(errorCode.name()), BAD_REQUEST, errorCode.getMessage());
    }
}
