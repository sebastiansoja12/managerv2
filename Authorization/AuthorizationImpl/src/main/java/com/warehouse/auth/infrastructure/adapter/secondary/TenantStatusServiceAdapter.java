package com.warehouse.auth.infrastructure.adapter.secondary;

import com.warehouse.auth.application.port.secondary.TenantStatusServicePort;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import org.springframework.beans.factory.ObjectProvider;

public class TenantStatusServiceAdapter implements TenantStatusServicePort {

    private final ObjectProvider<TenantApiService> tenantApiService;

    private final TenantAccessCache tenantAccessCache;

    public TenantStatusServiceAdapter(final ObjectProvider<TenantApiService> tenantApiService,
                                        final TenantAccessCache tenantAccessCache) {
        this.tenantApiService = tenantApiService;
        this.tenantAccessCache = tenantAccessCache;
    }

    @Override
    public boolean isActive(final TenantId tenantId) {
        return tenantAccessCache.findTenantActive(tenantId)
                .orElseGet(() -> {
                    final boolean active = tenantApiService.getObject().isActive(tenantId);
                    tenantAccessCache.putTenantActive(tenantId, active);
                    return active;
                });
    }
}
