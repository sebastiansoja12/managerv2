package com.warehouse.driverhub.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.driverhub.application.port.secondary.CurrentOperatorServicePort;

public class CurrentOperatorServiceAdapter implements CurrentOperatorServicePort {

    private final TenantContextProvider operatorContextProvider;

    public CurrentOperatorServiceAdapter(final TenantContextProvider operatorContextProvider) {
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public TenantId currentOperatorId() {
        return this.operatorContextProvider.currentOperatorId();
    }
}
