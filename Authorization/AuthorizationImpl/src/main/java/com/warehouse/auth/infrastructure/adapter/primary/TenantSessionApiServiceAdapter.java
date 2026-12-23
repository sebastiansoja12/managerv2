package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.TenantSessionApiService;
import com.warehouse.auth.application.port.primary.TenantSessionPort;
import com.warehouse.commonassets.identificator.TenantId;

public class TenantSessionApiServiceAdapter implements TenantSessionApiService {

    private final TenantSessionPort tenantSessionPort;

    public TenantSessionApiServiceAdapter(final TenantSessionPort tenantSessionPort) {
        this.tenantSessionPort = tenantSessionPort;
    }

    @Override
    public long countActiveSessions(final TenantId tenantId) {
        return tenantSessionPort.countActiveSessions(tenantId);
    }

    @Override
    public void revokeSessions(final TenantId tenantId) {
        tenantSessionPort.revokeSessions(tenantId);
    }
}
