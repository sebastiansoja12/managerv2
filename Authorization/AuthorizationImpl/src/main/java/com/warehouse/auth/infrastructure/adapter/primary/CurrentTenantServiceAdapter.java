package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.auth.application.port.primary.CurrentTenantPort;
import com.warehouse.commonassets.identificator.TenantId;

public class CurrentTenantServiceAdapter implements CurrentTenantService {

    private final CurrentTenantPort currentTenantPort;

    public CurrentTenantServiceAdapter(final CurrentTenantPort currentTenantPort) {
        this.currentTenantPort = currentTenantPort;
    }

    @Override
    public TenantId getCurrentTenantId() {
        return currentTenantPort.getCurrentTenantId();
    }
}
