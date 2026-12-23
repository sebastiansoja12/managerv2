package com.warehouse.billing.payment.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.function.Supplier;

public interface PaymentOperatorContextServicePort {

    <T> T runAs(final TenantId operatorId, final Supplier<T> operation);

    void runAs(final TenantId operatorId, final Runnable operation);
}
