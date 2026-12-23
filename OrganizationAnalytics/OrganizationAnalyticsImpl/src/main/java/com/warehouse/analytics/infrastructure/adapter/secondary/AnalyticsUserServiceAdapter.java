package com.warehouse.analytics.infrastructure.adapter.secondary;

import com.warehouse.analytics.application.port.secondary.AnalyticsUserServicePort;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;

public class AnalyticsUserServiceAdapter implements AnalyticsUserServicePort {

    private final TenantContextProvider operatorContextProvider;

    public AnalyticsUserServiceAdapter(final TenantContextProvider operatorContextProvider) {
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public UserId currentUserId() {
        return this.operatorContextProvider.currentUserId();
    }
}
