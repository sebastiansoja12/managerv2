package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

public class IntegrationDeadLetterNotFoundException extends ProblemDetailsException {

    public IntegrationDeadLetterNotFoundException(final IntegrationDeadLetterId id) {
        super(ProblemCode.INTEGRATION_DEAD_LETTER_NOT_FOUND, 404, "Dead letter not found: " + id.value());
    }
}
