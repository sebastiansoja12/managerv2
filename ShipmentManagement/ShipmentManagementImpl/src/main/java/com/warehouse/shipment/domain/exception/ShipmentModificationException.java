package com.warehouse.shipment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ShipmentModificationException extends RestException {

    public ShipmentModificationException(final String message) {
        super(ProblemCode.SHIPMENT_MODIFICATION, 400, message);
    }
}
