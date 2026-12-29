package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.consolidation-cancellation-requested", version = 1, topic = DeliveryTopics.REQUESTS)
public class DeliveryConsolidationCancellationRequestedIntegrationEvent extends DeliveryRequestedIntegrationEvent {

    private final DeliveryCancelReason reason;
    private final List<DeliveryTargetDto> resumedTargets;

    @JsonCreator
    public DeliveryConsolidationCancellationRequestedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("reason") final DeliveryCancelReason reason,
            @JsonProperty("resumedTargets") final List<DeliveryTargetDto> resumedTargets,
            @JsonProperty("requestedAt") final Instant requestedAt) {
        super(target, requestedAt);
        this.reason = reason;
        this.resumedTargets = resumedTargets;
    }

    @JsonProperty("reason")
    public DeliveryCancelReason reason() {
        return this.reason;
    }

    @JsonProperty("resumedTargets")
    public List<DeliveryTargetDto> resumedTargets() {
        return this.resumedTargets;
    }
}
