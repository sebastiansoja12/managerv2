package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.platformadministration.domain.vo.OperatorScope;

import java.util.function.Supplier;

public class OperatorScopeExecutor {

    private final TenantContext operatorContext;

    public OperatorScopeExecutor(final TenantContext operatorContext) {
        this.operatorContext = operatorContext;
    }

    public <T> T execute(final OperatorScope operatorScope, final Supplier<T> operation) {
        if (operatorScope.actingUserId() == null) {
            return operatorContext.runAs(operatorScope.operatorId(), operation);
        }
        return operatorContext.runAs(operatorScope.operatorId(), operatorScope.actingUserId(), operation);
    }
}
