package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.billing.payment.application.port.secondary.PaymentDeadlineServicePort;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;

import java.time.Duration;

public class PaymentDeadlineServiceAdapter implements PaymentDeadlineServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public PaymentDeadlineServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public Duration paymentDeadline() {
        return Duration.ofHours(this.tenantConfigurationApiService.getCurrentShipmentConfiguration()
                .paymentConfiguration().paymentDeadlineHours());
    }
}
