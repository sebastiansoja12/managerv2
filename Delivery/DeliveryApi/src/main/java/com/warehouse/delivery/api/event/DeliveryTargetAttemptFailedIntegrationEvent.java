package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.attempt-failed", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetAttemptFailedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DeliveryAttemptResult result;
    private final String comment;

    @JsonCreator
    public DeliveryTargetAttemptFailedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("result") final DeliveryAttemptResult result,
            @JsonProperty("comment") final String comment,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.result = result;
        this.comment = comment;
    }

    @JsonProperty("result")
    public DeliveryAttemptResult result() {
        return this.result;
    }

    @JsonProperty("comment")
    public String comment() {
        return this.comment;
    }
}
