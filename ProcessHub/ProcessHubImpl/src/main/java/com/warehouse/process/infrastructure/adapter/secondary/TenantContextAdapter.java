package com.warehouse.process.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.process.application.port.secondary.TenantContextPort;

public class TenantContextAdapter implements TenantContextPort {

    private final TenantContextProvider tenantContextProvider;
    private final TenantContext tenantContext;

    public TenantContextAdapter(final TenantContextProvider tenantContextProvider,
                                  final TenantContext tenantContext) {
        this.tenantContextProvider = tenantContextProvider;
        this.tenantContext = tenantContext;
    }

    @Override
    public TenantId getCurrentTenantId() {
        return this.tenantContextProvider.currentTenantId();
    }

    @Override
    public void runAs(final TenantId tenantId, final Runnable operation) {
        this.tenantContext.runAs(tenantId, operation);
    }
}
