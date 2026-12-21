package com.warehouse.organisationstructure.operator.application.port.primary;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;

import java.util.List;
import java.util.Set;

public interface OperatorPort {
    List<OperatorView> getAll();
    OperatorView getById(final OperatorId operatorId);
    boolean exists(final OperatorId operatorId);
    boolean isActive(final OperatorId operatorId);
    OperatorId create(final CreateOperatorCommand command);
    OperatorView update(final OperatorId operatorId, final UpdateOperatorCommand command);

    void assignRegisteringUser(final OperatorId operatorId, final UserId userId);
    Set<OperatorId> findAllActive();
}
