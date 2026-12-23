package com.warehouse.organisationstructure.operator.infrastructure.adapter.primary;

import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.dto.OperatorDto;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPort;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.primary.mapper.OperatorResponseMapper;

import java.util.Set;
import java.util.stream.Collectors;

public class OperatorServiceAdapter implements OperatorApiService {

    private final OperatorPort operatorPort;

    public OperatorServiceAdapter(final OperatorPort operatorPort) {
        this.operatorPort = operatorPort;
    }

    @Override
    public boolean exists(final TenantId operatorId) {
        return operatorPort.exists(operatorId);
    }

    @Override
    public boolean isActive(final TenantId operatorId) {
        return operatorPort.isActive(operatorId);
    }

    @Override
    public OperatorDto getById(final TenantId operatorId) {
        return OperatorResponseMapper.toDto(operatorPort.getById(operatorId));
    }

    @Override
    public Set<OperatorIdDto> findActiveOperators() {
        final Set<TenantId> operatorIds = operatorPort.findAllActive();
        return operatorIds.stream().map(operatorId -> new OperatorIdDto(operatorId.value())).collect(Collectors.toSet());
    }
}
