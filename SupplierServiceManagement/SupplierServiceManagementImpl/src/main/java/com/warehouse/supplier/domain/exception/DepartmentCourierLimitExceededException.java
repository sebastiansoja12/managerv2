package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class DepartmentCourierLimitExceededException extends BusinessException {
    public DepartmentCourierLimitExceededException(final String message) {
        super(ProblemCode.DEPARTMENT_COURIER_LIMIT_EXCEEDED, message);
    }
}
