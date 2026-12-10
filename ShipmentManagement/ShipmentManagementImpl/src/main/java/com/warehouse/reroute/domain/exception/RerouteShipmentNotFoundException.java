package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class RerouteShipmentNotFoundException extends RestException {

    public RerouteShipmentNotFoundException() {
        super(ProblemCode.REROUTE_SHIPMENT_NOT_FOUND, 404, "Shipment was not found");
    }
}
