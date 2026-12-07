package com.warehouse.commonassets.resilience;

import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ServiceUnavailableException extends ProblemDetailsException {

    private static final int SERVICE_UNAVAILABLE = 503;

    public ServiceUnavailableException(final String serviceName) {
        super("about:blank", "Service unavailable", SERVICE_UNAVAILABLE,
                "Service " + serviceName + " is temporarily unavailable");
    }
}
