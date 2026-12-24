package com.warehouse.auth.infrastructure.adapter.secondary;

import org.springframework.context.ApplicationEventPublisher;

import com.warehouse.auth.TenantUserEventPublisher;
import com.warehouse.auth.event.TenantCreatedEvent;

public class TenantUserEventPublisherAdapter implements TenantUserEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public TenantUserEventPublisherAdapter(final ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void sendEvent(final TenantCreatedEvent event) {
        applicationEventPublisher.publishEvent(event);
    }
}
