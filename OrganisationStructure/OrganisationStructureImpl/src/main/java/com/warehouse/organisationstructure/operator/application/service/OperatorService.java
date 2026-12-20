package com.warehouse.organisationstructure.operator.application.service;

import java.util.List;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public interface OperatorService {

    List<OperatorView> getAll();

    OperatorView getById(final OperatorId operatorId);

    boolean exists(final OperatorId operatorId);

    boolean isActive(final OperatorId operatorId);

    void create(final Operator operator, final OperatorConfiguration configuration);

    OperatorView update(final OperatorId operatorId, final UpdateOperatorCommand command);

    void assignRegisteringUser(final OperatorId operatorId, final UserId userId);
}
