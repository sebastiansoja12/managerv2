package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.billing.payment.application.port.secondary.PaymentTenantContextServicePort;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;

import java.util.function.Supplier;

public class PaymentTenantContextServiceAdapter implements PaymentTenantContextServicePort {

    private final TenantContext tenantContext;

    public PaymentTenantContextServiceAdapter(final TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Override
    public <T> T runAs(final TenantId tenantId, final Supplier<T> operation) {
        return this.tenantContext.runAs(tenantId, operation);
    }

    @Override
    public void runAs(final TenantId tenantId, final Runnable operation) {
        this.tenantContext.runAs(tenantId, operation);
    }
}
