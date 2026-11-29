package com.warehouse.eventoutbox.system;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "platform.system-variable.changed", version = 1, topic = SystemVariableTopics.SYSTEM_VARIABLES)
public record SystemVariableChangedIntegrationEvent(SystemVariableKey key, String value)
        implements IntegrationEvent, IntegrationEventKey {

    @JsonCreator
    public SystemVariableChangedIntegrationEvent(@JsonProperty("key") final SystemVariableKey key,
                                                 @JsonProperty("value") final String value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String eventKey() {
        return this.key.value();
    }
}
