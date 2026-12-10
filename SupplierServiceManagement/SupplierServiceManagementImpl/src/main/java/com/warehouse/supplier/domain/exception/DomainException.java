package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DomainException extends ProblemDetailsException {
    protected DomainException(final ProblemCode code, final String message) {
        super(code, 400, message);
    }
}
