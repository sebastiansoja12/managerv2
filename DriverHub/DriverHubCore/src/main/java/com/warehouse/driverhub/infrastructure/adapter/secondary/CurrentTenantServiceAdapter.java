package com.warehouse.driverhub.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.driverhub.application.port.secondary.CurrentTenantServicePort;

public class CurrentTenantServiceAdapter implements CurrentTenantServicePort {

    private final TenantContextProvider tenantContextProvider;

    public CurrentTenantServiceAdapter(final TenantContextProvider tenantContextProvider) {
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public TenantId currentTenantId() {
        return this.tenantContextProvider.currentTenantId();
    }
}
