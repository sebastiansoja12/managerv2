package com.warehouse.auth;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantSessionApiService {

    long countActiveSessions(final TenantId tenantId);

    void revokeSessions(final TenantId tenantId);
}
