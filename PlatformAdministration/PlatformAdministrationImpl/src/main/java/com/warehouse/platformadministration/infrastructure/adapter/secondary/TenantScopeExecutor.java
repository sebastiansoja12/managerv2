package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.function.Supplier;

public class TenantScopeExecutor {

    private final TenantContext tenantContext;

    public TenantScopeExecutor(final TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    public <T> T execute(final TenantScope tenantScope, final Supplier<T> operation) {
        if (tenantScope.actingUserId() == null) {
            return tenantContext.runAs(tenantScope.tenantId(), operation);
        }
        return tenantContext.runAs(tenantScope.tenantId(), tenantScope.actingUserId(), operation);
    }
}
