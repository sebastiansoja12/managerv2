package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

import java.util.List;
import java.util.Optional;

public interface IntegrationDeadLetterRepository {

    boolean exists(final DeadLetterSource source);

    Optional<IntegrationDeadLetter> find(final IntegrationDeadLetterId id);

    List<IntegrationDeadLetter> findByStatus(final IntegrationDeadLetterStatus status, final int limit);

    void save(final IntegrationDeadLetter deadLetter);
}
