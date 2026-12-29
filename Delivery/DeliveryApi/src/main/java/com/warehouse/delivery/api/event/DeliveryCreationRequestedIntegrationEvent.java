package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.creation-requested", version = 1, topic = DeliveryTopics.REQUESTS)
public class DeliveryCreationRequestedIntegrationEvent extends DeliveryRequestedIntegrationEvent {

    private final DeliveryRouteDto route;
    private final boolean signatureRequired;

    @JsonCreator
    public DeliveryCreationRequestedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("route") final DeliveryRouteDto route,
            @JsonProperty("signatureRequired") final boolean signatureRequired,
            @JsonProperty("requestedAt") final Instant requestedAt) {
        super(target, requestedAt);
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
