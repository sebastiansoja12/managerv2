package com.warehouse.organisationstructure.operator.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.domain.model.OperatorFactory;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.application.service.OperatorCommandValidator;
import com.warehouse.organisationstructure.operator.application.service.OperatorIdAllocator;
import com.warehouse.organisationstructure.operator.application.service.OperatorProvisioningDetailsAssembler;
import com.warehouse.organisationstructure.operator.application.service.OperatorService;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorProvisioningDetails;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OperatorPortImpl implements OperatorPort {

    private final OperatorService operatorService;
    private final OperatorFactory operatorFactory;
    private final OperatorCommandValidator operatorCommandValidator;
    private final OperatorProvisioningDetailsAssembler operatorProvisioningDetailsAssembler;
    private final OperatorIdAllocator operatorIdAllocator;

    public OperatorPortImpl(final OperatorService operatorService,
                            final OperatorFactory operatorFactory,
                            final OperatorCommandValidator operatorCommandValidator,
                            final OperatorProvisioningDetailsAssembler operatorProvisioningDetailsAssembler,
                            final OperatorIdAllocator operatorIdAllocator) {
        this.operatorService = operatorService;
        this.operatorFactory = operatorFactory;
        this.operatorCommandValidator = operatorCommandValidator;
        this.operatorProvisioningDetailsAssembler = operatorProvisioningDetailsAssembler;
        this.operatorIdAllocator = operatorIdAllocator;
    }

    @Override
    public List<OperatorView> getAll() {
        return operatorService.getAll();
    }

    @Override
    public OperatorView getById(final TenantId operatorId) {
        return operatorService.getById(operatorId);
    }

    @Override
    public boolean exists(final TenantId operatorId) {
        return operatorService.exists(operatorId);
    }

    @Override
    public boolean isActive(final TenantId operatorId) {
        return operatorService.isActive(operatorId);
    }

    @Override
    public TenantId create(final CreateOperatorCommand command) {
        operatorCommandValidator.validate(command);
        final TenantId operatorId = operatorIdAllocator.next();
        final OperatorProvisioningDetails provisioningDetails = operatorProvisioningDetailsAssembler.assemble(command);
        final Operator operator = operatorFactory.create(operatorId, command.details(), provisioningDetails);
        operatorService.create(operator, command.configuration());
        return operatorId;
    }

    @Override
    public OperatorView update(final TenantId operatorId, final UpdateOperatorCommand command) {
        operatorCommandValidator.validate(command);
        return operatorService.update(operatorId, command);
    }

    @Override
    public Set<TenantId> findAllActive() {
        return operatorService.getAll().stream()
                .map(view -> view.operator().operatorId())
                .collect(Collectors.toSet());
    }

    @Override
    public void assignRegisteringUser(final TenantId operatorId, final UserId userId) {
        operatorService.assignRegisteringUser(operatorId, userId);
    }
}
