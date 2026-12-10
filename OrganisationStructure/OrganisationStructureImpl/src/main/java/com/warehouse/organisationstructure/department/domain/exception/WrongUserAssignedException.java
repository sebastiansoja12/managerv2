package com.warehouse.organisationstructure.department.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class WrongUserAssignedException extends RestException {
    public WrongUserAssignedException(final String message) {
        super(ProblemCode.WRONG_USER_ASSIGNED, message);
    }
}
