package com.warehouse.billing.payment.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.function.Supplier;

public interface PaymentTenantContextServicePort {

    <T> T runAs(final TenantId tenantId, final Supplier<T> operation);

    void runAs(final TenantId tenantId, final Runnable operation);
}
