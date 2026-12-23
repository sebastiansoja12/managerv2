package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoicePaymentDeadlineServicePort;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;

import java.time.Duration;

public class InvoicePaymentDeadlineServiceAdapter implements InvoicePaymentDeadlineServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public InvoicePaymentDeadlineServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public Duration paymentDeadline() {
        return Duration.ofHours(this.tenantConfigurationApiService.getCurrentShipmentConfiguration()
                .paymentConfiguration().paymentDeadlineHours());
    }
}
