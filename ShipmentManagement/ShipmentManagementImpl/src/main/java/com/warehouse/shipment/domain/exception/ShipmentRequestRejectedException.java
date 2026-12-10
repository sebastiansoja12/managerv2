package com.warehouse.shipment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;

public class ShipmentRequestRejectedException extends ProblemDetailsException {

    private final ErrorCode errorCode;

    public ShipmentRequestRejectedException(final ErrorCode errorCode) {
        super(ProblemCode.valueOf(errorCode.name()), errorCode.getCode(), errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public ShipmentRequestRejectedException(final ErrorCode errorCode, final String detail) {
        super(ProblemCode.valueOf(errorCode.name()), errorCode.getCode(), detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
