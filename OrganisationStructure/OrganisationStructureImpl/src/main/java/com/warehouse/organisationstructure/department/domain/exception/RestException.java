package com.warehouse.organisationstructure.department.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class RestException extends ProblemDetailsException {
    protected RestException(final ProblemCode code, final String message) {
        super(code, 400, message);
    }
}
