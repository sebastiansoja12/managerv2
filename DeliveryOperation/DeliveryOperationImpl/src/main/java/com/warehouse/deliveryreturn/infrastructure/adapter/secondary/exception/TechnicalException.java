package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class TechnicalException extends RestException {

    public TechnicalException(Integer code, String msg) {
        super(ProblemCode.SHIPMENT_SERVICE_FAILURE, code, msg);
    }
}
