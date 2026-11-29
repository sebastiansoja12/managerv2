package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;

public interface IntegrationDeadLetterReplayServicePort {

    /** Sends the event again so that only the consumer group that failed it processes it. */
    void replay(final IntegrationDeadLetter deadLetter);
}
