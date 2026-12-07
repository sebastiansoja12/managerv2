package com.warehouse.supplier.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InfrastructureException extends ProblemDetailsException {
    protected InfrastructureException(final ProblemCode code, final String message) {
        super(code, 400, message);
    }
}
