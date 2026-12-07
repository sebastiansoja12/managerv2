package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class RerouteTokenAttemptsExceededException extends RestException {

    public RerouteTokenAttemptsExceededException() {
        super(ProblemCode.REROUTE_TOKEN_ATTEMPTS_EXCEEDED, 429, "Too many invalid attempts. Request a new token");
    }
}
