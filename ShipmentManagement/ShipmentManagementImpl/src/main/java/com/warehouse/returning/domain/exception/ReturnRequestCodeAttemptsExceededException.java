package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ReturnRequestCodeAttemptsExceededException extends RestException {
    public ReturnRequestCodeAttemptsExceededException() {
        super(ProblemCode.RETURN_REQUEST_CODE_ATTEMPTS_EXCEEDED, 429, "Too many invalid attempts. Request a new code");
    }
}
