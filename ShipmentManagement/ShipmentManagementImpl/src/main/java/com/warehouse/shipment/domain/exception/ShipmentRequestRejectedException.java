package com.warehouse.shipment.domain.exception;

import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;

public class ShipmentRequestRejectedException extends RuntimeException {

    private final ErrorCode errorCode;

    public ShipmentRequestRejectedException(final ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public ShipmentRequestRejectedException(final ErrorCode errorCode, final String detail) {
        super(detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
