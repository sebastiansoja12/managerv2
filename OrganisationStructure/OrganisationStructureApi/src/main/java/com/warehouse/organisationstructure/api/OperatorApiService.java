package com.warehouse.organisationstructure.api;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.OperatorDto;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;

import java.util.Set;

public interface OperatorApiService {
    boolean exists(final TenantId operatorId);
    boolean isActive(final TenantId operatorId);
    OperatorDto getById(final TenantId operatorId);
    Set<OperatorIdDto> findActiveOperators();
}
