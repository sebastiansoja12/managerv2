package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentId;

public class SelfDepartmentConnectionException extends ProblemDetailsException {

    public SelfDepartmentConnectionException(final DepartmentId departmentId) {
        super(ProblemCode.SELF_DEPARTMENT_CONNECTION, 400, "Department cannot be connected to itself: " + departmentId.getValue());
    }
}
