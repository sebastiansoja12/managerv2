package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantContextServicePort;

public class TenantContextServiceAdapter implements TenantContextServicePort {

    private final TenantContext tenantContext;

    public TenantContextServiceAdapter(final TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Override
    public void runInContext(final TenantId tenantId, final Runnable operation) {
        tenantContext.runAs(tenantId, operation);
    }

    @Override
    public void runInContext(final TenantId tenantId, final UserId userId, final Runnable operation) {
        tenantContext.runAs(tenantId, userId, operation);
    }
}
