package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class MissingRerouteEmailException extends RestException {

    public MissingRerouteEmailException() {
        super(ProblemCode.MISSING_REROUTE_EMAIL, 422, "Shipment has no e-mail address to send the reroute token to");
    }
}
