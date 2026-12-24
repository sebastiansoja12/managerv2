package com.warehouse.supplierconfiguration.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.supplierconfiguration.application.port.secondary.TenantBaselineServicePort;
import com.warehouse.supplierconfiguration.domain.vo.TenantBaseline;
import com.warehouse.supplierconfiguration.infrastructure.adapter.secondary.mapper.TenantBaselineMapper;

public class TenantBaselineServiceAdapter implements TenantBaselineServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public TenantBaselineServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public TenantBaseline currentBaseline() {
        return TenantBaselineMapper.map(this.tenantConfigurationApiService.getCurrentShipmentConfiguration());
    }
}
