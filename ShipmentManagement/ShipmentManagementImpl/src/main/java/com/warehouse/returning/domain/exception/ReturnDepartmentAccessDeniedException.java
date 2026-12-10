package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ReturnDepartmentAccessDeniedException extends ProblemDetailsException {

    public ReturnDepartmentAccessDeniedException(final String message) {
        super(ProblemCode.RETURN_DEPARTMENT_ACCESS_DENIED, 403, message);
    }
}
