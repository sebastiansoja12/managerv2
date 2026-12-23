package com.warehouse.organisationstructure.operator.application.service;

import java.util.List;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

public interface OperatorService {

    List<OperatorView> getAll();

    OperatorView getById(final TenantId operatorId);

    boolean exists(final TenantId operatorId);

    boolean isActive(final TenantId operatorId);

    void create(final Operator operator, final OperatorConfiguration configuration);

    OperatorView update(final TenantId operatorId, final UpdateOperatorCommand command);

    void assignRegisteringUser(final TenantId operatorId, final UserId userId);
}
