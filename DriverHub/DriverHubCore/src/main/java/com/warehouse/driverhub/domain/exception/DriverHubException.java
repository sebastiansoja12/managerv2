package com.warehouse.driverhub.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;


public class DriverHubException extends ProblemDetailsException {

    public DriverHubException(final int status, final ProblemCode code, final String message) {
        super(code, status, message);
    }

    public static DriverHubException notFound(final String message) {
        return new DriverHubException(404, ProblemCode.CARRIER_NOT_FOUND, message);
    }

    public static DriverHubException invalid(final String message) {
        return new DriverHubException(400, ProblemCode.CARRIER_INVALID, message);
    }
}
