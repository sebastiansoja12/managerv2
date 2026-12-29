package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.consolidated", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetsConsolidatedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DeliveryRouteDto route;
    private final List<DeliveryTargetDto> consolidatedTargets;

    @JsonCreator
    public DeliveryTargetsConsolidatedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("route") final DeliveryRouteDto route,
            @JsonProperty("consolidatedTargets") final List<DeliveryTargetDto> consolidatedTargets,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.route = route;
        this.consolidatedTargets = consolidatedTargets;
    }

    @JsonProperty("route")
    public DeliveryRouteDto route() {
        return this.route;
    }

    @JsonProperty("consolidatedTargets")
    public List<DeliveryTargetDto> consolidatedTargets() {
        return this.consolidatedTargets;
    }
}
