package com.warehouse.organisationstructure.subscription.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InvalidSubscriptionException extends ProblemDetailsException {

    public InvalidSubscriptionException(final String message) {
        super(ProblemCode.INVALID_SUBSCRIPTION, 400, message);
    }
}
