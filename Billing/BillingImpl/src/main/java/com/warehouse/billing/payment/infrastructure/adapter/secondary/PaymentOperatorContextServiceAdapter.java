package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.billing.payment.application.port.secondary.PaymentOperatorContextServicePort;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;

import java.util.function.Supplier;

public class PaymentOperatorContextServiceAdapter implements PaymentOperatorContextServicePort {

    private final TenantContext operatorContext;

    public PaymentOperatorContextServiceAdapter(final TenantContext operatorContext) {
        this.operatorContext = operatorContext;
    }

    @Override
    public <T> T runAs(final TenantId operatorId, final Supplier<T> operation) {
        return this.operatorContext.runAs(operatorId, operation);
    }

    @Override
    public void runAs(final TenantId operatorId, final Runnable operation) {
        this.operatorContext.runAs(operatorId, operation);
    }
}
