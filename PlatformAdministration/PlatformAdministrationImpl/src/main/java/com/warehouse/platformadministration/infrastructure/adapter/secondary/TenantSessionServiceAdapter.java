package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.auth.TenantSessionApiService;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;

public class TenantSessionServiceAdapter implements TenantSessionServicePort {

    private final TenantSessionApiService tenantSessionApiService;

    public TenantSessionServiceAdapter(final TenantSessionApiService tenantSessionApiService) {
        this.tenantSessionApiService = tenantSessionApiService;
    }

    @Override
    public long countActiveSessions(final TenantId tenantId) {
        return tenantSessionApiService.countActiveSessions(tenantId);
    }

    @Override
    public void revokeSessions(final TenantId tenantId) {
        tenantSessionApiService.revokeSessions(tenantId);
    }
}
