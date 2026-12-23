package com.warehouse.process.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.process.application.port.secondary.OperatorContextPort;

public class OperatorContextAdapter implements OperatorContextPort {

    private final TenantContextProvider operatorContextProvider;
    private final TenantContext operatorContext;

    public OperatorContextAdapter(final TenantContextProvider operatorContextProvider,
                                  final TenantContext operatorContext) {
        this.operatorContextProvider = operatorContextProvider;
        this.operatorContext = operatorContext;
    }

    @Override
    public TenantId getCurrentOperatorId() {
        return this.operatorContextProvider.currentOperatorId();
    }

    @Override
    public void runAs(final TenantId operatorId, final Runnable operation) {
        this.operatorContext.runAs(operatorId, operation);
    }
}
