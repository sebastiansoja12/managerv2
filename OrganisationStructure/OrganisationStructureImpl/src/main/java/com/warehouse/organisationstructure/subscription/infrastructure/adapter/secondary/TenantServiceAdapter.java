package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantServicePort;
import com.warehouse.organisationstructure.api.TenantApiService;

public class TenantServiceAdapter implements TenantServicePort {

    private final TenantApiService tenantApiService;

    public TenantServiceAdapter(final TenantApiService tenantApiService) {
        this.tenantApiService = tenantApiService;
    }

    @Override
    public boolean exists(final TenantId tenantId) {
        return tenantApiService.exists(tenantId);
    }
}
