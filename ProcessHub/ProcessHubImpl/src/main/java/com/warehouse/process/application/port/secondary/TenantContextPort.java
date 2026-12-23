package com.warehouse.process.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantContextPort {

    TenantId getCurrentTenantId();

    void runAs(final TenantId tenantId, final Runnable operation);
}
