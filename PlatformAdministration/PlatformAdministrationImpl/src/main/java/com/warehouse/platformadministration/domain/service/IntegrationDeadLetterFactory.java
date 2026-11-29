package com.warehouse.platformadministration.domain.service;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

public class IntegrationDeadLetterFactory {

    public IntegrationDeadLetter create(final CollectedDeadLetter collected) {
        return new IntegrationDeadLetter(IntegrationDeadLetterId.nextId(), collected.source(),
                collected.originalTopic(), collected.consumerGroup(), collected.eventType(), collected.messageKey(),
                collected.payload(), collected.headers(), collected.errorClass(), collected.errorMessage(),
                collected.attempts(), collected.failedAt(), IntegrationDeadLetterStatus.NEW, null, null, null);
    }
}
