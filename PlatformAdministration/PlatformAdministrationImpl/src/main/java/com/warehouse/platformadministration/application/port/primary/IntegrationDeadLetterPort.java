package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

import java.util.List;

public interface IntegrationDeadLetterPort {

    void collect(final CollectedDeadLetter collected);

    List<IntegrationDeadLetter> list(final IntegrationDeadLetterStatus status);

    IntegrationDeadLetter retry(final IntegrationDeadLetterId id);

    IntegrationDeadLetter discard(final IntegrationDeadLetterId id);
}
