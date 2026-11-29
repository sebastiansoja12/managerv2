package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.platformadministration.application.port.primary.command.ChangeSystemVariableCommand;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableEventServicePort;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableRepository;
import com.warehouse.platformadministration.application.service.PlatformOwnerGuard;
import com.warehouse.platformadministration.domain.model.SystemVariable;
import com.warehouse.platformadministration.domain.model.SystemVariableCatalog;
import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.platformadministration.domain.exception.InvalidSystemVariableValueException;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import com.warehouse.platformadministration.domain.vo.SystemVariableView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SystemVariablePortImpl implements SystemVariablePort {

    private static final Logger log = LoggerFactory.getLogger(SystemVariablePortImpl.class);

    private final SystemVariableCatalog catalog;

    private final SystemVariableRepository systemVariableRepository;

    private final SystemVariableEventServicePort systemVariableEventServicePort;

    private final PlatformOwnerGuard platformOwnerGuard;

    private final TransactionOperations transactionOperations;

    private final Clock clock;

    public SystemVariablePortImpl(final SystemVariableCatalog catalog,
                                  final SystemVariableRepository systemVariableRepository,
                                  final SystemVariableEventServicePort systemVariableEventServicePort,
                                  final PlatformOwnerGuard platformOwnerGuard,
                                  final TransactionOperations transactionOperations,
                                  final Clock clock) {
        this.catalog = catalog;
        this.systemVariableRepository = systemVariableRepository;
        this.systemVariableEventServicePort = systemVariableEventServicePort;
        this.platformOwnerGuard = platformOwnerGuard;
        this.transactionOperations = transactionOperations;
        this.clock = clock;
    }

    @Override
    public List<SystemVariableView> list() {
        return catalog.definitions().stream()
                .map(definition -> new SystemVariableView(definition,
                        systemVariableRepository.find(definition.key())))
                .toList();
    }

    @Override
    public SystemVariableView change(final ChangeSystemVariableCommand command) {
        final PlatformActor actor = platformOwnerGuard.requirePlatformOwner();
        final SystemVariableDefinition<?> definition = catalog.definitionOf(command.key());
        final String value;
        try {
            value = definition.normalize(command.value());
        } catch (final IllegalArgumentException exception) {
            throw new InvalidSystemVariableValueException(exception.getMessage(), exception);
        }
        final SystemVariable saved = transactionOperations.execute(status -> {
            final SystemVariable systemVariable = systemVariableRepository.save(new SystemVariable(
                    command.key(), value, actor.username(), Instant.now(clock)));
            systemVariableEventServicePort.publishChanged(systemVariable);
            return systemVariable;
        });
        log.warn("System variable {} set to {} by platform owner {}", command.key().value(), value,
                actor.username());
        return new SystemVariableView(definition, Optional.ofNullable(saved));
    }

    @Override
    public void republishStored() {
        transactionOperations.executeWithoutResult(status -> systemVariableRepository.findAll().stream()
                .filter(systemVariable -> catalog.defines(systemVariable.key()))
                .forEach(systemVariableEventServicePort::publishChanged));
    }
}
