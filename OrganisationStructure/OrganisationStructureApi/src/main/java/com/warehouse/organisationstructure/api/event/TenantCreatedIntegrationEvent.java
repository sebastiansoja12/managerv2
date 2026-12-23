package com.warehouse.organisationstructure.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;
import com.warehouse.commonassets.kafka.infrastructure.annotation.KafkaTopic;
import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "tenant.created", version = 1, topic = TenantTopics.CONFIGURATION_CREATE)
@KafkaTopic("${manager.kafka.topics.tenant-configuration-create:tenant.configuration.create}")
public record TenantCreatedIntegrationEvent(
        TenantId tenantId,
        TenantConfigurationDto configuration,
        Instant timestamp
) implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return String.valueOf(this.tenantId.getValue());
    }
}
