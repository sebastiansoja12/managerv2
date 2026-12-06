package com.warehouse.returntoken.infrastructure.adapter.secondary.event;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.context.IntegrationEventContext;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.kafka.KafkaEventHeaders;
import com.warehouse.returntoken.application.event.ReturnTokenIntegrationEvent;

@Component
public class ReturnTokenIntegrationEventContext implements IntegrationEventContext {

    @Override
    public Map<String, String> attributes(final IntegrationEvent event) {
        final Map<String, String> attributes = new LinkedHashMap<>();
        if (event instanceof final ReturnTokenIntegrationEvent returnTokenEvent) {
            attributes.put(KafkaEventHeaders.OPERATOR_ID, String.valueOf(returnTokenEvent.operatorId().value()));
            attributes.put(KafkaEventHeaders.DEPARTMENT_ID, String.valueOf(returnTokenEvent.departmentId().value()));
        }
        return attributes;
    }
}
