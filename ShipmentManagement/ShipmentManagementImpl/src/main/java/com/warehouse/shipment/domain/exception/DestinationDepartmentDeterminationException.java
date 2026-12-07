package com.warehouse.shipment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;

public class DestinationDepartmentDeterminationException extends RestException {

    public DestinationDepartmentDeterminationException(final ErrorCode code) {
        super(ProblemCode.valueOf(code.name()), code.getCode(), code.getMessage());
    }
}
