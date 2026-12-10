package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

public class IntegrationDeadLetterAlreadyResolvedException extends ProblemDetailsException {

    public IntegrationDeadLetterAlreadyResolvedException(final IntegrationDeadLetterId id,
                                                         final IntegrationDeadLetterStatus status) {
        super(ProblemCode.INTEGRATION_DEAD_LETTER_ALREADY_RESOLVED, 409, "Dead letter " + id.value() + " is already " + status);
    }
}
