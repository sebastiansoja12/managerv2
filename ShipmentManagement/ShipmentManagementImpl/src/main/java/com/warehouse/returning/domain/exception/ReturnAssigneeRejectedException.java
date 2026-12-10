package com.warehouse.returning.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ReturnAssigneeRejectedException extends ProblemDetailsException {

    public ReturnAssigneeRejectedException(final String message) {
        super(ProblemCode.RETURN_ASSIGNEE_REJECTED, 422, message);
    }
}
