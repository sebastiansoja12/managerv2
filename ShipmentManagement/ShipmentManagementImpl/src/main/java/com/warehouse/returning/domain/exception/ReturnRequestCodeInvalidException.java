package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ReturnRequestCodeInvalidException extends RestException {
    public ReturnRequestCodeInvalidException() {
        super(ProblemCode.RETURN_REQUEST_CODE_INVALID, 403, "Return request code is invalid");
    }
}
