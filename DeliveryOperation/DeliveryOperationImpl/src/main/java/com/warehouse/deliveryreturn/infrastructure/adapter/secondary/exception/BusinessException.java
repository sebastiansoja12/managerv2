package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class BusinessException extends RestException {
    public BusinessException(Integer code, String msg) {
        this(ProblemCode.SHIPMENT_SERVICE_REJECTED, code, msg);
    }

    protected BusinessException(final ProblemCode problemCode, final Integer code, final String msg) {
        super(problemCode, code, msg);
    }
}
