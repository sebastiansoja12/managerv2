package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class RerouteTokenRequestsExceededException extends RestException {

    public RerouteTokenRequestsExceededException() {
        super(ProblemCode.REROUTE_TOKEN_REQUESTS_EXCEEDED, 429, "Too many tokens requested. Try again later");
    }
}
