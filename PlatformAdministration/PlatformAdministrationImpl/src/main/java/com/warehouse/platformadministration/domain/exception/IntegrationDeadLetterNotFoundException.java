package com.warehouse.platformadministration.domain.exception;

import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

public class IntegrationDeadLetterNotFoundException extends RuntimeException {

    public IntegrationDeadLetterNotFoundException(final IntegrationDeadLetterId id) {
        super("Dead letter not found: " + id.value());
    }
}
