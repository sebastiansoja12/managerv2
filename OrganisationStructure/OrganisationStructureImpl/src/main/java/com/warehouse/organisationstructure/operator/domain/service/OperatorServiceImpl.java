package com.warehouse.organisationstructure.operator.domain.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operator.application.service.OperatorConfigurationResolver;
import com.warehouse.organisationstructure.operator.domain.event.OperatorChangedEvent;
import com.warehouse.organisationstructure.operator.domain.event.OperatorCreatedEvent;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.domain.model.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.port.secondary.OperatorRepository;
import com.warehouse.organisationstructure.operator.domain.registry.DomainContext;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public class OperatorServiceImpl implements OperatorService {

    private static final long MIN_OPERATOR_ID = 10000L;
    private static final long MAX_OPERATOR_ID = 99999L;

    private final OperatorRepository operatorRepository;
    private final OperatorConfigurationServicePort operatorConfigurationServicePort;
    private final OperatorConfigurationResolver operatorConfigurationResolver;
    private final Clock clock;

    public OperatorServiceImpl(final OperatorRepository operatorRepository,
                               final OperatorConfigurationServicePort operatorConfigurationServicePort,
                               final OperatorConfigurationResolver operatorConfigurationResolver,
                               final Clock clock) {
        this.operatorRepository = operatorRepository;
        this.operatorConfigurationServicePort = operatorConfigurationServicePort;
        this.operatorConfigurationResolver = operatorConfigurationResolver;
        this.clock = clock;
    }

    @Override
    public List<OperatorView> getAll() {
        return operatorRepository.findAll()
                .stream()
                .map(Operator::snapshot)
                .map(snapshot -> new OperatorView(snapshot, operatorConfigurationResolver.resolve(snapshot)))
                .toList();
    }

    @Override
    public OperatorView getById(final OperatorId operatorId) {
        final Operator operator = load(operatorId);
        return new OperatorView(operator.snapshot(), operatorConfigurationResolver.resolve(operator.snapshot()));
    }

    @Override
    public boolean exists(final OperatorId operatorId) {
        return operatorRepository.existsById(operatorId);
    }

    @Override
    public boolean isActive(final OperatorId operatorId) {
        return operatorRepository.findById(operatorId)
                .map(Operator::isActive)
                .orElse(false);
    }

    @Override
    @Transactional
    public void create(final Operator operator, final OperatorConfiguration configuration) {
        this.operatorRepository.save(operator);
        this.operatorConfigurationServicePort.save(operator.getOperatorId(),
                operatorConfigurationResolver.requestedOrDefault(configuration, operator.snapshot()));
        DomainContext.eventPublisher().publishEvent(new OperatorCreatedEvent(operator.snapshot(), clock.instant()));
    }

    @Override
    @Transactional
    public OperatorView update(final OperatorId operatorId, final UpdateOperatorCommand command) {
        final Operator operator = load(operatorId);
        operator.update(command.details(), command.status(), clock.instant());
        this.operatorRepository.save(operator);
        this.operatorConfigurationServicePort.save(operatorId, command.configuration());
        DomainContext.eventPublisher().publishEvent(new OperatorChangedEvent(operator.snapshot(), clock.instant()));
        return getById(operatorId);
    }

    @Override
    public synchronized OperatorId nextOperatorId() {
        long nextValue = operatorRepository.findMaxOperatorIdValue()
                .map(value -> Math.max(value + 1, MIN_OPERATOR_ID))
                .orElse(MIN_OPERATOR_ID);
        while (nextValue <= MAX_OPERATOR_ID) {
            final OperatorId operatorId = OperatorId.of(nextValue);
            if (!operatorRepository.existsById(operatorId)) {
                return operatorId;
            }
            nextValue++;
        }
        throw new IllegalStateException("No available 5 digit operator id");
    }

    @Override
    public void assignRegisteringUser(final OperatorId operatorId, final UserId userId) {
        final Operator operator = load(operatorId);
        operator.assignRegisteringUser(userId, clock.instant());
        this.operatorRepository.save(operator);
    }

    private Operator load(final OperatorId operatorId) {
        return operatorRepository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("Operator not found: " + operatorId));
    }
}
