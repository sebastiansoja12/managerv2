package com.warehouse.organisationstructure.operatorconfiguration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InvalidOperatorConfigurationException extends ProblemDetailsException {

    public InvalidOperatorConfigurationException(final String message) {
        super(ProblemCode.INVALID_OPERATOR_CONFIGURATION, 400, message);
    }
}
