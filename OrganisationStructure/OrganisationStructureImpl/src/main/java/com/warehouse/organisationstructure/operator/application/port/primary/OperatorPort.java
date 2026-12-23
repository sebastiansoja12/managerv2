package com.warehouse.organisationstructure.operator.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;

import java.util.List;
import java.util.Set;

public interface OperatorPort {
    List<OperatorView> getAll();
    OperatorView getById(final TenantId operatorId);
    boolean exists(final TenantId operatorId);
    boolean isActive(final TenantId operatorId);
    TenantId create(final CreateOperatorCommand command);
    OperatorView update(final TenantId operatorId, final UpdateOperatorCommand command);

    void assignRegisteringUser(final TenantId operatorId, final UserId userId);
    Set<TenantId> findAllActive();
}
