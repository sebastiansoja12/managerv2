package com.warehouse.deliverynetwork.application.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentCode;

public class UnknownDepartmentCodeException extends ProblemDetailsException {

    public UnknownDepartmentCodeException(final DepartmentCode departmentCode) {
        super(ProblemCode.UNKNOWN_DEPARTMENT_CODE, 400, "Department code does not exist in the operator directory: " + departmentCode.getValue());
    }
}
