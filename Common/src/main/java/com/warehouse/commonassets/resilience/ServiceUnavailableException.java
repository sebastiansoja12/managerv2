package com.warehouse.commonassets.resilience;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ServiceUnavailableException extends ProblemDetailsException {

    private static final int SERVICE_UNAVAILABLE = 503;

    public ServiceUnavailableException(final String serviceName) {
        super(ProblemCode.SERVICE_UNAVAILABLE, SERVICE_UNAVAILABLE,
                "Service " + serviceName + " is temporarily unavailable");
    }
}
