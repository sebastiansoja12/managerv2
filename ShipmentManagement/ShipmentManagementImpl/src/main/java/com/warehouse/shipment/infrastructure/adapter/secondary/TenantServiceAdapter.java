package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.shipment.application.port.secondary.TenantServicePort;

public class TenantServiceAdapter implements TenantServicePort {

    private final TenantApiService tenantApiService;

    public TenantServiceAdapter(final TenantApiService tenantApiService) {
        this.tenantApiService = tenantApiService;
    }

    @Override
    public boolean isActive(final TenantId tenantId) {
        return this.tenantApiService.isActive(tenantId);
    }
}
