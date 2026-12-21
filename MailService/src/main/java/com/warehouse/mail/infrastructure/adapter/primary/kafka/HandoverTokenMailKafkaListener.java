package com.warehouse.mail.infrastructure.adapter.primary.kafka;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.mail.application.port.primary.MailPort;
import com.warehouse.mail.infrastructure.adapter.primary.kafka.event.HandoverTokenIssuedIntegrationEvent;
import com.warehouse.mail.infrastructure.adapter.primary.mapper.HandoverTokenMailRequestMapper;

public class HandoverTokenMailKafkaListener {

    private final MailPort mailPort;
    private final HandoverTokenMailRequestMapper handoverTokenMailRequestMapper;

    public HandoverTokenMailKafkaListener(final MailPort mailPort,
                                          final HandoverTokenMailRequestMapper handoverTokenMailRequestMapper) {
        this.mailPort = mailPort;
        this.handoverTokenMailRequestMapper = handoverTokenMailRequestMapper;
    }

    @IntegrationEventListener(group = "manager-mail-handover-token-issued")
    public void handle(final HandoverTokenIssuedIntegrationEvent event) {
        this.mailPort.send(this.handoverTokenMailRequestMapper.map(event));
    }
}
