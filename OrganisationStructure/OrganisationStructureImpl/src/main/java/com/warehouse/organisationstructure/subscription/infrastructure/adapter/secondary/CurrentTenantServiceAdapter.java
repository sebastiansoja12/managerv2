package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentTenantServicePort;

import java.util.Optional;

public class CurrentTenantServiceAdapter implements CurrentTenantServicePort {

    private final TenantContextProvider tenantContextProvider;

    public CurrentTenantServiceAdapter(final TenantContextProvider tenantContextProvider) {
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public Optional<TenantId> currentTenantId() {
        return tenantContextProvider.currentContext()
                .map(TenantDetails::tenantId);
    }
}
