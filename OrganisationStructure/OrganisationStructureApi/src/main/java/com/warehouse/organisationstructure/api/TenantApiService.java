package com.warehouse.organisationstructure.api;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;

import java.util.Set;

public interface TenantApiService {
    boolean exists(final TenantId tenantId);
    boolean isActive(final TenantId tenantId);
    TenantDto getById(final TenantId tenantId);
    Set<TenantIdDto> findActiveTenants();
}
