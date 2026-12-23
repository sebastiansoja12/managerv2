package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import com.warehouse.organisationstructure.api.TenantSubscriptionApiService;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPort;

public class TenantSubscriptionServiceAdapter implements TenantSubscriptionApiService {

    private final TenantSubscriptionPort tenantSubscriptionPort;

    public TenantSubscriptionServiceAdapter(final TenantSubscriptionPort tenantSubscriptionPort) {
        this.tenantSubscriptionPort = tenantSubscriptionPort;
    }

    @Override
    public boolean isCurrentAccessAllowed() {
        return tenantSubscriptionPort.isCurrentAccessAllowed();
    }
}
