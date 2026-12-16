package com.warehouse.auth.infrastructure.adapter.secondary;

import org.springframework.context.ApplicationEventPublisher;

import com.warehouse.auth.domain.event.UserEvent;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;

public class SpringUserEventPublisher implements UserEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringUserEventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(final UserEvent event) {
        applicationEventPublisher.publishEvent(event);
    }
}
