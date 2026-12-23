package com.warehouse.auth;

import com.warehouse.auth.event.TenantCreatedEvent;

public interface TenantUserEventPublisher {
    void sendEvent(final TenantCreatedEvent event);
}
