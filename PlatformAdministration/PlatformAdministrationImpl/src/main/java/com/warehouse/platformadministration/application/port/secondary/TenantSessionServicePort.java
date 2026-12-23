package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantSessionServicePort {

    long countActiveSessions(final TenantId tenantId);

    void revokeSessions(final TenantId tenantId);
}
