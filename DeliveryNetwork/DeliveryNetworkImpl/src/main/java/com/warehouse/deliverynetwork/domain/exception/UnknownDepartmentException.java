package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentId;

public class UnknownDepartmentException extends ProblemDetailsException {

    public UnknownDepartmentException(final DepartmentId departmentId) {
        super(ProblemCode.UNKNOWN_DEPARTMENT, 400, "Department does not exist in the tenant directory: " + departmentId.getValue());
    }
}
