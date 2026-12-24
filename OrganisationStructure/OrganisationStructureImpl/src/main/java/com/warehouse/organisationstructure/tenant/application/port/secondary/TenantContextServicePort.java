package com.warehouse.organisationstructure.tenant.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface TenantContextServicePort {

    void runInContext(final TenantId tenantId, final Runnable operation);

    void runInContext(final TenantId tenantId, final UserId userId, final Runnable operation);
}
