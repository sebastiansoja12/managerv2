package com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.OperatorConfigurationService;

public class OperatorConfigurationServiceAdapter implements OperatorConfigurationServicePort {

    private final OperatorConfigurationService operatorConfigurationService;

    public OperatorConfigurationServiceAdapter(final OperatorConfigurationService operatorConfigurationService) {
        this.operatorConfigurationService = operatorConfigurationService;
    }

    @Override
    public Optional<OperatorConfiguration> findByOperatorId(final OperatorId operatorId) {
        return operatorConfigurationService.getByOperatorId(operatorId);
    }

    @Override
    public void save(final OperatorId operatorId, final OperatorConfiguration configuration) {
        operatorConfigurationService.create(operatorId, configuration);
    }
}
