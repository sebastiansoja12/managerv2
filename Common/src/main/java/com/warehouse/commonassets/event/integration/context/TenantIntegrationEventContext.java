package com.warehouse.commonassets.event.integration.context;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.eventoutbox.integration.context.IntegrationEventContext;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.kafka.KafkaEventHeaders;

import tools.jackson.databind.node.ObjectNode;

@Component
public class TenantIntegrationEventContext implements IntegrationEventContext {

    private final ObjectProvider<TenantContextProvider> tenantContextProvider;

    public TenantIntegrationEventContext(final ObjectProvider<TenantContextProvider> tenantContextProvider) {
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public Map<String, String> attributes(final IntegrationEvent event) {
        final Map<String, String> attributes = new LinkedHashMap<>();
        currentContext().ifPresent(context -> {
            if (context.tenantId() != null) {
                attributes.put(KafkaEventHeaders.TENANT_ID, String.valueOf(context.tenantId().getValue()));
            }
            if (context.userId() != null) {
                attributes.put(KafkaEventHeaders.USER_ID, String.valueOf(context.userId().getValue()));
            }
            if (context.departmentId() != null) {
                attributes.put(KafkaEventHeaders.DEPARTMENT_ID, String.valueOf(context.departmentId().getValue()));
            }
        });
        return attributes;
    }

    @Override
    public void enrichLegacyPayload(final ObjectNode payload, final Map<String, String> attributes) {
        putIdentifier(payload, KafkaEventHeaders.TENANT_ID, attributes.get(KafkaEventHeaders.TENANT_ID));
        putIdentifier(payload, KafkaEventHeaders.USER_ID, attributes.get(KafkaEventHeaders.USER_ID));
        putIdentifier(payload, KafkaEventHeaders.DEPARTMENT_ID, attributes.get(KafkaEventHeaders.DEPARTMENT_ID));
    }

    private Optional<TenantDetails> currentContext() {
        final TenantContextProvider provider = this.tenantContextProvider.getIfAvailable();
        return provider == null ? Optional.empty() : provider.currentContext();
    }

    private static void putIdentifier(final ObjectNode payload, final String name, final String value) {
        if (value == null && payload.has(name)) {
            return;
        }
        if (value == null) {
            payload.putNull(name);
            return;
        }
        payload.putObject(name).put("value", Long.parseLong(value));
    }
}
