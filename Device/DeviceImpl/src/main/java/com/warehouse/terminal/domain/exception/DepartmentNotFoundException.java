package com.warehouse.terminal.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DepartmentNotFoundException extends ProblemDetailsException {

    private static final String message = "Department %s not found";

    public DepartmentNotFoundException(final Object value) {
        super(ProblemCode.DEPARTMENT_NOT_FOUND, 404, String.format(message, value));
    }
}
