package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ReturnRequestCodeRequestsExceededException extends RestException {
    public ReturnRequestCodeRequestsExceededException() {
        super(ProblemCode.RETURN_REQUEST_CODE_REQUESTS_EXCEEDED, 429, "Too many code requests. Try again later");
    }
}
