package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterReplayServicePort;
import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterRepository;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.service.PlatformOwnerGuard;
import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.exception.IntegrationDeadLetterAlreadyResolvedException;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.service.IntegrationDeadLetterFactory;
import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class IntegrationDeadLetterPortImplTest {

    private static final Instant NOW = Instant.parse("2026-11-29T23:00:00Z");

    private static final CollectedDeadLetter COLLECTED = new CollectedDeadLetter(
            new DeadLetterSource("shipment.events.delivery.dlt", 0, 7L), "shipment.events", "delivery",
            "shipment.status.changed", "SH-1", "{}", Map.of("ce_type", "shipment.status.changed"),
            "java.lang.IllegalStateException", "database down", 4, NOW.minusSeconds(60));

    private final IntegrationDeadLetterRepository repository = mock(IntegrationDeadLetterRepository.class);

    private final IntegrationDeadLetterReplayServicePort replayServicePort = mock(IntegrationDeadLetterReplayServicePort.class);

    private final PlatformActorServicePort platformActorServicePort = mock(PlatformActorServicePort.class);

    private final IntegrationDeadLetterFactory factory = new IntegrationDeadLetterFactory();

    private final AtomicBoolean rolledBack = new AtomicBoolean();

    private final TransactionOperations transactionOperations = new TransactionOperations() {
        @Override
        public <T> T execute(final TransactionCallback<T> action) {
            try {
                return action.doInTransaction(null);
            } catch (final RuntimeException exception) {
                rolledBack.set(true);
                throw exception;
            }
        }
    };

    private final IntegrationDeadLetterPort port = new IntegrationDeadLetterPortImpl(repository, replayServicePort,
            factory, new PlatformOwnerGuard(platformActorServicePort), transactionOperations,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldStoreNewDeadLetterOnce() {
        when(repository.exists(COLLECTED.source())).thenReturn(false, true);

        port.collect(COLLECTED);
        port.collect(COLLECTED);

        final ArgumentCaptor<IntegrationDeadLetter> saved = ArgumentCaptor.forClass(IntegrationDeadLetter.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(IntegrationDeadLetterStatus.NEW);
        assertThat(saved.getValue().getConsumerGroup()).isEqualTo("delivery");
    }

    @Test
    void shouldMarkRetriedBeforeReplaying() {
        final IntegrationDeadLetter deadLetter = factory.create(COLLECTED);
        actingAs(false);
        when(repository.find(deadLetter.getId())).thenReturn(Optional.of(deadLetter));

        final IntegrationDeadLetter retried = port.retry(deadLetter.getId());

        final InOrder order = inOrder(repository, replayServicePort);
        order.verify(repository).save(deadLetter);
        order.verify(replayServicePort).replay(deadLetter);
        assertThat(retried.getStatus()).isEqualTo(IntegrationDeadLetterStatus.RETRIED);
        assertThat(retried.getResolvedBy()).isEqualTo("owner");
        assertThat(retried.getResolvedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldRollBackRetryWhenReplayFails() {
        final IntegrationDeadLetter deadLetter = factory.create(COLLECTED);
        actingAs(false);
        when(repository.find(deadLetter.getId())).thenReturn(Optional.of(deadLetter));
        doThrow(new IllegalStateException("kafka down")).when(replayServicePort).replay(any());

        assertThatThrownBy(() -> port.retry(deadLetter.getId())).isInstanceOf(IllegalStateException.class);
        assertThat(rolledBack).isTrue();
    }

    @Test
    void shouldNotReplayWhenAnotherRequestResolvedDeadLetterFirst() {
        final IntegrationDeadLetter deadLetter = factory.create(COLLECTED);
        actingAs(false);
        when(repository.find(deadLetter.getId())).thenReturn(Optional.of(deadLetter));
        doThrow(new OptimisticLockingFailureException("stale"))
                .when(repository).save(deadLetter);

        assertThatThrownBy(() -> port.retry(deadLetter.getId()))
                .isInstanceOf(OptimisticLockingFailureException.class);
        verifyNoInteractions(replayServicePort);
    }

    @Test
    void shouldNotResolveDeadLetterTwice() {
        final IntegrationDeadLetter deadLetter = factory.create(COLLECTED);
        actingAs(false);
        when(repository.find(deadLetter.getId())).thenReturn(Optional.of(deadLetter));
        port.discard(deadLetter.getId());

        assertThatThrownBy(() -> port.retry(deadLetter.getId()))
                .isInstanceOf(IntegrationDeadLetterAlreadyResolvedException.class);
        verifyNoInteractions(replayServicePort);
    }

    @Test
    void shouldNotAllowRetryDuringImpersonation() {
        actingAs(true);

        assertThatThrownBy(() -> port.retry(factory.create(COLLECTED).getId()))
                .isInstanceOf(PlatformActorRequiredException.class);
        verifyNoInteractions(replayServicePort);
    }

    private void actingAs(final boolean impersonation) {
        when(platformActorServicePort.currentActor()).thenReturn(Optional.of(impersonation
                ? new PlatformActor(new PlatformOwnerId(1L), "owner", true, new UserId(5L), OperatorId.of(20L))
                : new PlatformActor(new PlatformOwnerId(1L), "owner", false, null, null)));
    }
}
