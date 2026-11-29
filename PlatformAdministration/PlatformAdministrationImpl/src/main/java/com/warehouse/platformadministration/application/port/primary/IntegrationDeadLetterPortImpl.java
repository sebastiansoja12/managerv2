package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterReplayServicePort;
import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterRepository;
import com.warehouse.platformadministration.application.service.PlatformOwnerGuard;
import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.exception.IntegrationDeadLetterNotFoundException;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.service.IntegrationDeadLetterFactory;
import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class IntegrationDeadLetterPortImpl implements IntegrationDeadLetterPort {

    private static final Logger log = LoggerFactory.getLogger(IntegrationDeadLetterPortImpl.class);

    private static final int LIST_LIMIT = 200;

    private final IntegrationDeadLetterRepository repository;

    private final IntegrationDeadLetterReplayServicePort replayServicePort;

    private final IntegrationDeadLetterFactory factory;

    private final PlatformOwnerGuard platformOwnerGuard;

    private final TransactionOperations transactionOperations;

    private final Clock clock;

    public IntegrationDeadLetterPortImpl(final IntegrationDeadLetterRepository repository,
                                         final IntegrationDeadLetterReplayServicePort replayServicePort,
                                         final IntegrationDeadLetterFactory factory,
                                         final PlatformOwnerGuard platformOwnerGuard,
                                         final TransactionOperations transactionOperations,
                                         final Clock clock) {
        this.repository = repository;
        this.replayServicePort = replayServicePort;
        this.factory = factory;
        this.platformOwnerGuard = platformOwnerGuard;
        this.transactionOperations = transactionOperations;
        this.clock = clock;
    }

    @Override
    public void collect(final CollectedDeadLetter collected) {
        if (repository.exists(collected.source())) {
            return;
        }
        repository.save(factory.create(collected));
        log.warn("Integration event {} failed in group {} after {} attempts: {}", collected.eventType(),
                collected.consumerGroup(), collected.attempts(), collected.errorMessage());
    }

    @Override
    public List<IntegrationDeadLetter> list(final IntegrationDeadLetterStatus status) {
        return repository.findByStatus(status, LIST_LIMIT);
    }

    @Override
    public IntegrationDeadLetter retry(final IntegrationDeadLetterId id) {
        final PlatformActor actor = platformOwnerGuard.requirePlatformOwner();
        final IntegrationDeadLetter deadLetter = transactionOperations.execute(status -> {
            final IntegrationDeadLetter found = repository.find(id)
                    .orElseThrow(() -> new IntegrationDeadLetterNotFoundException(id));
            found.markRetried(actor.username(), Instant.now(clock));
            repository.save(found);
            replayServicePort.replay(found);
            return found;
        });
        log.warn("Dead letter {} ({}, group {}) retried by platform owner {}", id.value(), deadLetter.getEventType(),
                deadLetter.getConsumerGroup(), actor.username());
        return deadLetter;
    }

    @Override
    public IntegrationDeadLetter discard(final IntegrationDeadLetterId id) {
        final PlatformActor actor = platformOwnerGuard.requirePlatformOwner();
        final IntegrationDeadLetter deadLetter = repository.find(id)
                .orElseThrow(() -> new IntegrationDeadLetterNotFoundException(id));
        deadLetter.discard(actor.username(), Instant.now(clock));
        repository.save(deadLetter);
        return deadLetter;
    }
}
