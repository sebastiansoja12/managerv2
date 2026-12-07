package com.warehouse.logisticsdelivery.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DestinationDepartmentNotResolvedException extends ProblemDetailsException {

    public DestinationDepartmentNotResolvedException(final String message) {
        super(ProblemCode.DESTINATION_DEPARTMENT_NOT_RESOLVED, 422, message);
    }
}
