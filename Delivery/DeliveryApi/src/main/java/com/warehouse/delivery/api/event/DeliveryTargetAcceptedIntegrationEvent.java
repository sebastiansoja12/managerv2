package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.accepted", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetAcceptedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    @JsonCreator
    public DeliveryTargetAcceptedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
    }
}
