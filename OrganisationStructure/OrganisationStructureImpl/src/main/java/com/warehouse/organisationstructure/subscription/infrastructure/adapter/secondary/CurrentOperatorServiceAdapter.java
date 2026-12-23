package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentOperatorServicePort;

import java.util.Optional;

public class CurrentOperatorServiceAdapter implements CurrentOperatorServicePort {

    private final TenantContextProvider operatorContextProvider;

    public CurrentOperatorServiceAdapter(final TenantContextProvider operatorContextProvider) {
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public Optional<TenantId> currentOperatorId() {
        return operatorContextProvider.currentContext()
                .map(TenantDetails::operatorId);
    }
}
