package com.warehouse.handovertoken.application.listener;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.handovertoken.application.event.HandoverTokenIssuedIntegrationEvent;
import com.warehouse.handovertoken.domain.event.HandoverTokenIssued;
import com.warehouse.handovertoken.domain.vo.HandoverTokenSnapshot;

@Component
public class HandoverTokenIntegrationEventTranslator {

    @IntegrationEventTranslation
    public HandoverTokenIssuedIntegrationEvent translate(final HandoverTokenIssued event) {
        final HandoverTokenSnapshot snapshot = event.snapshot();
        return new HandoverTokenIssuedIntegrationEvent(UUID.randomUUID(), snapshot.shipmentId(),
                event.trackingNumber(), snapshot.operatorId(), event.code().value(), event.recipient().email(),
                event.recipient().firstName(), event.recipient().countryCode(), snapshot.expiresAt(),
                event.getTimestamp());
    }
}
