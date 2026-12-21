package com.warehouse.handovertoken.infrastructure.adapter.primary.kafka;

import org.springframework.stereotype.Component;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.domain.vo.HandoverRecipient;
import com.warehouse.handovertoken.infrastructure.adapter.primary.kafka.event.HandoverTokenRequestedIntegrationEvent;

@Component
public class HandoverTokenRequestListener {

    private final HandoverTokenPort handoverTokenPort;

    public HandoverTokenRequestListener(final HandoverTokenPort handoverTokenPort) {
        this.handoverTokenPort = handoverTokenPort;
    }

    @IntegrationEventListener(group = "delivery-protection-handover-token-requested")
    public void handle(final HandoverTokenRequestedIntegrationEvent event) {
        handoverTokenPort.issue(new IssueHandoverTokenCommand(new HandoverTokenRequestId(event.requestId()),
                event.shipmentId(), event.trackingNumber(), event.operatorId(),
                new HandoverRecipient(event.recipientEmail(), event.recipientFirstName(),
                        event.recipientCountryCode()),
                event.requestedAt()));
    }
}
