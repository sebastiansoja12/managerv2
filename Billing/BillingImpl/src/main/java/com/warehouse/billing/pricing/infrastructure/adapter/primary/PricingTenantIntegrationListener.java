package com.warehouse.billing.pricing.infrastructure.adapter.primary;

import com.warehouse.billing.pricing.application.port.primary.PricingPort;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;
import org.springframework.stereotype.Component;

@Component
public class PricingTenantIntegrationListener {

    private final PricingPort pricingPort;

    public PricingTenantIntegrationListener(final PricingPort pricingPort) {
        this.pricingPort = pricingPort;
    }

    @IntegrationEventListener(group = "manager-billing-pricing")
    public void handle(final TenantCreatedIntegrationEvent event) {
        this.pricingPort.createDefaultPriceList(event.tenantId());
    }
}
