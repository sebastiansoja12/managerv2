package com.warehouse.supplier.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.supplier.application.port.secondary.TenantServicePort;
import com.warehouse.supplier.infrastructure.adapter.secondary.mapper.OutputRequestMapper;

import java.util.Set;

public class TenantServiceAdapter implements TenantServicePort {

    private final TenantApiService tenantApiService;

    public TenantServiceAdapter(final TenantApiService tenantApiService) {
        this.tenantApiService = tenantApiService;
    }

    @Override
    public Set<TenantId> findActiveTenants() {
        final Set<TenantIdDto> tenantIds = this.tenantApiService.findActiveTenants();
        return OutputRequestMapper.map(tenantIds);
    }
}
