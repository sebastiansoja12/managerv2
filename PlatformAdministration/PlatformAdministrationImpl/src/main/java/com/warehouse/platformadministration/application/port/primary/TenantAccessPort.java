package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.TenantAccess;

public interface TenantAccessPort {

    TenantAccess findAccess(final TenantId tenantId);

    void revokeSessions(final TenantId tenantId);
}
