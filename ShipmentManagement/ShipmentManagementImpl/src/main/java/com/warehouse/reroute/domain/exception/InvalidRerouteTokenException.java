package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class InvalidRerouteTokenException extends RestException {

    public InvalidRerouteTokenException() {
        super(ProblemCode.INVALID_REROUTE_TOKEN, 403, "Invalid reroute token");
    }
}
