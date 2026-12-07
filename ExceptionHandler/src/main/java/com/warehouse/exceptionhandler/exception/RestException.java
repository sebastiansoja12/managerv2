package com.warehouse.exceptionhandler.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class RestException extends ProblemDetailsException {

    public RestException(final ProblemCode code, final int status, final String exMessage) {
        super(code, status, exMessage);
    }
}
