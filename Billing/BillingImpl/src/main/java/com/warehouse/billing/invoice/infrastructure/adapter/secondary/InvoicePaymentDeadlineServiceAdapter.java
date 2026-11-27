package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoicePaymentDeadlineServicePort;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;

import java.time.Duration;

public class InvoicePaymentDeadlineServiceAdapter implements InvoicePaymentDeadlineServicePort {

    private final OperatorConfigurationApiService operatorConfigurationApiService;

    public InvoicePaymentDeadlineServiceAdapter(final OperatorConfigurationApiService operatorConfigurationApiService) {
        this.operatorConfigurationApiService = operatorConfigurationApiService;
    }

    @Override
    public Duration paymentDeadline() {
        return Duration.ofHours(this.operatorConfigurationApiService.getCurrentShipmentConfiguration()
                .paymentConfiguration().paymentDeadlineHours());
    }
}
