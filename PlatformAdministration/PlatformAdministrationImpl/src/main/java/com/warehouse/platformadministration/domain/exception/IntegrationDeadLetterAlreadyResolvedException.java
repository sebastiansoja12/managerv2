package com.warehouse.platformadministration.domain.exception;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

public class IntegrationDeadLetterAlreadyResolvedException extends RuntimeException {

    public IntegrationDeadLetterAlreadyResolvedException(final IntegrationDeadLetterId id,
                                                         final IntegrationDeadLetterStatus status) {
        super("Dead letter " + id.value() + " is already " + status);
    }
}
