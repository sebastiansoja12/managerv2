package com.warehouse.reroute.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class RerouteTokenExpiredException extends RestException {

    public RerouteTokenExpiredException() {
        super(ProblemCode.REROUTE_TOKEN_EXPIRED, 410, "Reroute token expired or was already used. Request a new token");
    }
}
