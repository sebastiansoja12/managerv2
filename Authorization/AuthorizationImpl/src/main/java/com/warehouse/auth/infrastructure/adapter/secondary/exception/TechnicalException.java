package com.warehouse.auth.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class TechnicalException extends ProblemDetailsException {
    public TechnicalException(final String exMessage, final Exception exception) {
        super(ProblemCode.USER_NOT_FOUND, 404, exMessage);
        initCause(exception);
    }
}
