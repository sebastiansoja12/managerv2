package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import java.util.Map;

public class OperatorDataErasureNotAllowedException extends ProblemDetailsException {

    private final String reason;

    public OperatorDataErasureNotAllowedException(final String reason, final String message) {
        super(ProblemCode.valueOf("ERASURE_" + reason), 409, message, Map.of("reason", reason));
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
