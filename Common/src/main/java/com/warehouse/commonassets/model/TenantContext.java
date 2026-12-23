package com.warehouse.commonassets.model;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantContext {
    TenantId tenantId();
    void assignTenant(final TenantId tenantId);
}
