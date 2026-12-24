package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPort;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignStarterSubscriptionCommand;
import org.springframework.stereotype.Component;

@Component
public class TenantSubscriptionKafkaEventListener {

    private final TenantSubscriptionPort tenantSubscriptionPort;

    public TenantSubscriptionKafkaEventListener(final TenantSubscriptionPort tenantSubscriptionPort) {
        this.tenantSubscriptionPort = tenantSubscriptionPort;
    }

    @IntegrationEventListener(group = "manager-tenant-subscription-create")
    public void handle(final TenantCreatedIntegrationEvent event) {
        tenantSubscriptionPort.assignStarter(new AssignStarterSubscriptionCommand(event.tenantId(),
                event.timestamp()));
    }
}
