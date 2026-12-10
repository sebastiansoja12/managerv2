package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class DepartmentNotFoundException extends BusinessException {

    public DepartmentNotFoundException(final String message) {
        super(ProblemCode.DEPARTMENT_NOT_FOUND, message);
    }
}
