package com.warehouse.terminal.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class UserNotFoundException extends ProblemDetailsException {

    private static final String message = "User %s not found";

    public UserNotFoundException(final Object value) {
        super(ProblemCode.USER_NOT_FOUND, 404, String.format(message, value));
    }
}
