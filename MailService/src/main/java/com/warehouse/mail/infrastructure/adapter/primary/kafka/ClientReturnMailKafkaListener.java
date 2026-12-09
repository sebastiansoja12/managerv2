package com.warehouse.mail.infrastructure.adapter.primary.kafka;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.mail.application.port.primary.MailPort;
import com.warehouse.mail.infrastructure.adapter.primary.mapper.ClientReturnMailRequestMapper;
import com.warehouse.returning.api.event.ClientReturnCreatedIntegrationEvent;
import com.warehouse.returning.api.event.ReturnRequestCodeIssuedIntegrationEvent;

public class ClientReturnMailKafkaListener {

    private final MailPort mailPort;
    private final ClientReturnMailRequestMapper clientReturnMailRequestMapper;

    public ClientReturnMailKafkaListener(final MailPort mailPort,
                                         final ClientReturnMailRequestMapper clientReturnMailRequestMapper) {
        this.mailPort = mailPort;
        this.clientReturnMailRequestMapper = clientReturnMailRequestMapper;
    }

    @IntegrationEventListener(group = "manager-mail-return-request-code-issued")
    public void handle(final ReturnRequestCodeIssuedIntegrationEvent event) {
        this.mailPort.send(this.clientReturnMailRequestMapper.map(event));
    }

    @IntegrationEventListener(group = "manager-mail-client-return-created")
    public void handle(final ClientReturnCreatedIntegrationEvent event) {
        this.mailPort.send(this.clientReturnMailRequestMapper.map(event));
    }
}
