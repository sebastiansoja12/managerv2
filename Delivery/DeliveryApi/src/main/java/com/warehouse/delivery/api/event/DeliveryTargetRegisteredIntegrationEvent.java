package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.registered", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetRegisteredIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DeliveryRouteDto route;
    private final boolean signatureRequired;

    @JsonCreator
    public DeliveryTargetRegisteredIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("route") final DeliveryRouteDto route,
            @JsonProperty("signatureRequired") final boolean signatureRequired,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.route = route;
        this.signatureRequired = signatureRequired;
    }

    @JsonProperty("route")
    public DeliveryRouteDto route() {
        return this.route;
    }

    @JsonProperty("signatureRequired")
    public boolean signatureRequired() {
        return this.signatureRequired;
    }
}
