package com.warehouse.auth.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantSessionPort {

    long countActiveSessions(final TenantId tenantId);

    void revokeSessions(final TenantId tenantId);
}
