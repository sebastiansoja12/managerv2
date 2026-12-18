package com.warehouse.supplierconfiguration.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.supplierconfiguration.application.port.secondary.OperatorBaselineServicePort;
import com.warehouse.supplierconfiguration.domain.vo.OperatorBaseline;
import com.warehouse.supplierconfiguration.infrastructure.adapter.secondary.mapper.OperatorBaselineMapper;

public class OperatorBaselineServiceAdapter implements OperatorBaselineServicePort {

    private final OperatorConfigurationApiService operatorConfigurationApiService;

    public OperatorBaselineServiceAdapter(final OperatorConfigurationApiService operatorConfigurationApiService) {
        this.operatorConfigurationApiService = operatorConfigurationApiService;
    }

    @Override
    public OperatorBaseline currentBaseline() {
        return OperatorBaselineMapper.map(this.operatorConfigurationApiService.getCurrentShipmentConfiguration());
    }
}
