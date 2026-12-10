package com.warehouse.shipment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;

public class ShipmentPaymentException extends RestException {

    public ShipmentPaymentException(ErrorCode code) {
        super(ProblemCode.valueOf(code.name()), code.getCode(), code.getMessage());
    }
}
