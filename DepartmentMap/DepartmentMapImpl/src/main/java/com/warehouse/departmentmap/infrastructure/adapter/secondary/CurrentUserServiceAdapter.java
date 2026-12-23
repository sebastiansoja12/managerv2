package com.warehouse.departmentmap.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.departmentmap.application.port.secondary.CurrentUserServicePort;

public class CurrentUserServiceAdapter implements CurrentUserServicePort {

    private final TenantContextProvider operatorContextProvider;

    public CurrentUserServiceAdapter(final TenantContextProvider operatorContextProvider) {
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public TenantId currentOperatorId() {
        return this.operatorContextProvider.currentOperatorId();
    }

    @Override
    public UserId currentUserId() {
        return this.operatorContextProvider.currentUserId();
    }
}
