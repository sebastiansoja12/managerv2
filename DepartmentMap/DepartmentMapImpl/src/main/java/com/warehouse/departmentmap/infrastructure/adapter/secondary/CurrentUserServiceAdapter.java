package com.warehouse.departmentmap.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.departmentmap.application.port.secondary.CurrentUserServicePort;

public class CurrentUserServiceAdapter implements CurrentUserServicePort {

    private final TenantContextProvider tenantContextProvider;

    public CurrentUserServiceAdapter(final TenantContextProvider tenantContextProvider) {
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public TenantId currentTenantId() {
        return this.tenantContextProvider.currentTenantId();
    }

    @Override
    public UserId currentUserId() {
        return this.tenantContextProvider.currentUserId();
    }
}
