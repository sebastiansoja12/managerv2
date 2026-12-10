package com.warehouse.returning.infrastructure.adapter.primary.kafka;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.infrastructure.adapter.primary.kafka.event.ReturnAuthorizedIntegrationEvent;

@Component
public class ReturnAuthorizationListener {

    private final ReturnPort returnPort;

    public ReturnAuthorizationListener(final ReturnPort returnPort) {
        this.returnPort = returnPort;
    }

    @IntegrationEventListener(group = "returning-track-manager-return-authorized")
    public void handle(final ReturnAuthorizedIntegrationEvent event) {
        returnPort.authorize(event.shipmentId(), event.operatorId());
    }
}
