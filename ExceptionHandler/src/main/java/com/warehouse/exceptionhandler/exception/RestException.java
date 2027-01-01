package com.warehouse.exceptionhandler.exception;

import java.util.Map;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class RestException extends ProblemDetailsException {

    public RestException(final ProblemCode code, final int status, final String exMessage) {
        super(code, status, exMessage);
    }

    public RestException(final ProblemCode code, final int status, final String exMessage,
                         final Map<String, Object> properties) {
        super(code, status, exMessage, properties);
    }
}
