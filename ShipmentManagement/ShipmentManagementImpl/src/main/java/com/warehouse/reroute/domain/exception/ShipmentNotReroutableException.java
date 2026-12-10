package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ShipmentNotReroutableException extends RestException {

    public ShipmentNotReroutableException() {
        super(ProblemCode.SHIPMENT_NOT_REROUTABLE, 409, "Shipment data can no longer be changed");
    }
}
