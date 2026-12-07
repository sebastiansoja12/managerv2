package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.OperatorId;

public class OperatorNotFoundException extends ProblemDetailsException {

    public OperatorNotFoundException(final OperatorId operatorId) {
        super(ProblemCode.OPERATOR_NOT_FOUND, 404, "Operator " + operatorId + " does not exist");
    }
}
