package com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorContextServicePort;

public class OperatorContextServiceAdapter implements OperatorContextServicePort {

    private final TenantContext operatorContext;

    public OperatorContextServiceAdapter(final TenantContext operatorContext) {
        this.operatorContext = operatorContext;
    }

    @Override
    public void runInContext(final TenantId operatorId, final Runnable operation) {
        operatorContext.runAs(operatorId, operation);
    }

    @Override
    public void runInContext(final TenantId operatorId, final UserId userId, final Runnable operation) {
        operatorContext.runAs(operatorId, userId, operation);
    }
}
