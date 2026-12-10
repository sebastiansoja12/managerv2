package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;

public class ReturnRequestAlreadyRegisteredException extends RestException {
    public ReturnRequestAlreadyRegisteredException() {
        super(ProblemCode.RETURN_REQUEST_ALREADY_REGISTERED, 409, "A return for this shipment is already registered");
    }
}
