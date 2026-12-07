package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentId;

public class UnavailableDepartmentException extends ProblemDetailsException {

    public UnavailableDepartmentException(final DepartmentId departmentId) {
        super(ProblemCode.UNAVAILABLE_DEPARTMENT, 400, "Department is not available for delivery network connections: " + departmentId.getValue());
    }
}
