package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.withdrawn", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetWithdrawnIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DeliveryCancelReason reason;

    @JsonCreator
    public DeliveryTargetWithdrawnIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("reason") final DeliveryCancelReason reason,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.reason = reason;
    }

    @JsonProperty("reason")
    public DeliveryCancelReason reason() {
        return this.reason;
    }
}
