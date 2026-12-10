package com.warehouse.auth.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class BusinessException extends ProblemDetailsException {
    public BusinessException(final String exMessage, final Exception exception) {
        super(ProblemCode.USER_NOT_FOUND, 404, exMessage);
        initCause(exception);
    }

    public BusinessException(final String exMessage) {
        super(ProblemCode.USER_NOT_FOUND, 404, exMessage);
    }
}
