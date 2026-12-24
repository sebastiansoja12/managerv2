package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary;

import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper.TenantResponseMapper;

import java.util.Set;
import java.util.stream.Collectors;

public class TenantServiceAdapter implements TenantApiService {

    private final TenantPort tenantPort;

    public TenantServiceAdapter(final TenantPort tenantPort) {
        this.tenantPort = tenantPort;
    }

    @Override
    public boolean exists(final TenantId tenantId) {
        return tenantPort.exists(tenantId);
    }

    @Override
    public boolean isActive(final TenantId tenantId) {
        return tenantPort.isActive(tenantId);
    }

    @Override
    public TenantDto getById(final TenantId tenantId) {
        return TenantResponseMapper.toDto(tenantPort.getById(tenantId));
    }

    @Override
    public Set<TenantIdDto> findActiveTenants() {
        final Set<TenantId> tenantIds = tenantPort.findAllActive();
        return tenantIds.stream().map(tenantId -> new TenantIdDto(tenantId.value())).collect(Collectors.toSet());
    }
}
