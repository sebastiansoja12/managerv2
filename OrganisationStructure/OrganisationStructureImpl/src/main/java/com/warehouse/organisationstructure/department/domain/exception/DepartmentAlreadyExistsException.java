package com.warehouse.organisationstructure.department.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class DepartmentAlreadyExistsException extends RestException {
    public DepartmentAlreadyExistsException(final String message) {
        super(ProblemCode.DEPARTMENT_ALREADY_EXISTS, message);
    }
}
