package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ReturnRequestCodeExpiredException extends RestException {
    public ReturnRequestCodeExpiredException() {
        super(ProblemCode.RETURN_REQUEST_CODE_EXPIRED, 410, "Return request code has expired. Request a new code");
    }
}
