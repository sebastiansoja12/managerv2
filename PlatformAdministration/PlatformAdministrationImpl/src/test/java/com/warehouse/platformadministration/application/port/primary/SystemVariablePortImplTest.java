package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.platformadministration.application.port.primary.command.ChangeSystemVariableCommand;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableEventServicePort;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableRepository;
import com.warehouse.platformadministration.application.service.PlatformOwnerGuard;
import com.warehouse.platformadministration.domain.exception.InvalidSystemVariableValueException;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.exception.SystemVariableNotFoundException;
import com.warehouse.platformadministration.domain.model.SystemVariable;
import com.warehouse.platformadministration.domain.model.SystemVariableCatalog;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import com.warehouse.platformadministration.domain.vo.SystemVariableView;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class SystemVariablePortImplTest {

    private static final Instant NOW = Instant.parse("2026-11-29T22:00:00Z");

    enum Publisher { RELAY, DEBEZIUM }

    private static final SystemVariableDefinition<Publisher> OUTBOX_PUBLISHER =
            SystemVariableDefinition.ofEnum("outbox.publisher", Publisher.class, Publisher.RELAY, "outbox");

    private static final SystemVariableCatalog CATALOG = new SystemVariableCatalog(List.of(OUTBOX_PUBLISHER,
            SystemVariableDefinition.ofInteger("test.limit", 10, 1, 100, "limit")));

    private final SystemVariableRepository repository = mock(SystemVariableRepository.class);

    private final SystemVariableEventServicePort eventServicePort = mock(SystemVariableEventServicePort.class);

    private final PlatformActorServicePort platformActorServicePort = mock(PlatformActorServicePort.class);

    private final SystemVariablePort port = new SystemVariablePortImpl(CATALOG, repository, eventServicePort,
            new PlatformOwnerGuard(platformActorServicePort), TransactionOperations.withoutTransaction(),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldListDefaultValueWhenVariableWasNeverSet() {
        when(repository.find(any())).thenReturn(Optional.empty());

        final List<SystemVariableView> variables = port.list();

        assertThat(variables).extracting(view -> view.definition().key().value())
                .containsExactly("outbox.publisher", "test.limit");
        assertThat(variables.get(0).value()).isEqualTo("RELAY");
        assertThat(variables.get(1).value()).isEqualTo("10");
    }

    @Test
    void shouldStoreAndPublishChangedValue() {
        actingAs(false);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        final SystemVariableView view = port.change(
                new ChangeSystemVariableCommand(OUTBOX_PUBLISHER.key(), "debezium"));

        final SystemVariable expected = new SystemVariable(OUTBOX_PUBLISHER.key(), "DEBEZIUM", "owner", NOW);
        verify(repository).save(expected);
        verify(eventServicePort).publishChanged(expected);
        assertThat(view.value()).isEqualTo("DEBEZIUM");
    }

    @Test
    void shouldRejectValueOutsideAllowedValues() {
        actingAs(false);

        assertThatThrownBy(() -> port.change(
                new ChangeSystemVariableCommand(OUTBOX_PUBLISHER.key(), "KAFKA")))
                .isInstanceOf(InvalidSystemVariableValueException.class);
        verifyNoInteractions(repository, eventServicePort);
    }

    @Test
    void shouldRejectIntegerOutsideRange() {
        actingAs(false);

        assertThatThrownBy(() -> port.change(
                new ChangeSystemVariableCommand(new SystemVariableKey("test.limit"), "500")))
                .isInstanceOf(InvalidSystemVariableValueException.class)
                .hasMessageContaining("between 1 and 100");
    }

    @Test
    void shouldRejectUnknownVariable() {
        actingAs(false);

        assertThatThrownBy(() -> port.change(
                new ChangeSystemVariableCommand(new SystemVariableKey("unknown"), "x")))
                .isInstanceOf(SystemVariableNotFoundException.class);
    }

    @Test
    void shouldNotAllowChangeDuringImpersonation() {
        actingAs(true);

        assertThatThrownBy(() -> port.change(
                new ChangeSystemVariableCommand(OUTBOX_PUBLISHER.key(), "DEBEZIUM")))
                .isInstanceOf(PlatformActorRequiredException.class);
        verifyNoInteractions(repository, eventServicePort);
    }

    @Test
    void shouldRepublishOnlyVariablesFromCatalog() {
        final SystemVariable outbox = new SystemVariable(OUTBOX_PUBLISHER.key(), "DEBEZIUM", "owner", NOW);
        when(repository.findAll()).thenReturn(List.of(outbox,
                new SystemVariable(new SystemVariableKey("removed"), "x", "owner", NOW)));

        port.republishStored();

        verify(eventServicePort).publishChanged(outbox);
        verifyNoMoreInteractions(eventServicePort);
    }

    private void actingAs(final boolean impersonation) {
        when(platformActorServicePort.currentActor()).thenReturn(Optional.of(impersonation
                ? new PlatformActor(new PlatformOwnerId(1L), "owner", true, new UserId(5L), OperatorId.of(20L))
                : new PlatformActor(new PlatformOwnerId(1L), "owner", false, null, null)));
    }
}
