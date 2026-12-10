package com.warehouse.organisationstructure.department.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class DepartmentStatusChangeForbiddenException extends RestException {
    public DepartmentStatusChangeForbiddenException(final String message) {
        super(ProblemCode.DEPARTMENT_STATUS_CHANGE_FORBIDDEN, message);
    }
}
