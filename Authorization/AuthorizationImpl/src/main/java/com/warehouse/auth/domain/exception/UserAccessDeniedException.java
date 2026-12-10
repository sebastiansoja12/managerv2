package com.warehouse.auth.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class UserAccessDeniedException extends ProblemDetailsException {

    public UserAccessDeniedException(final String message) {
        super(ProblemCode.USER_ACCESS_DENIED, 403, message);
    }
}
