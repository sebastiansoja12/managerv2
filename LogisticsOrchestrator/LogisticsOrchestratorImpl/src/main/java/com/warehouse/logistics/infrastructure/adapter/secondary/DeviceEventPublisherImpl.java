package com.warehouse.logistics.infrastructure.adapter.secondary;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.warehouse.terminal.DeviceEventPublisher;
import com.warehouse.terminal.event.AgentEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DeviceEventPublisherImpl implements DeviceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DeviceEventPublisherImpl.class);

    private final ApplicationEventPublisher eventPublisher;

    public DeviceEventPublisherImpl(final ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void send(final AgentEvent event) {
        logEvent(event);
        eventPublisher.publishEvent(event);
    }

    private void logEvent(final AgentEvent event) {
        log.info("Publishing event {}", event.getClass().getSimpleName());
    }
}
