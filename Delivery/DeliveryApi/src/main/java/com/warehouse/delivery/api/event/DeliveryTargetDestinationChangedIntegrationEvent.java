package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.destination-changed", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetDestinationChangedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DepartmentId destinationDepartmentId;

    @JsonCreator
    public DeliveryTargetDestinationChangedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("destinationDepartmentId") final DepartmentId destinationDepartmentId,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.destinationDepartmentId = destinationDepartmentId;
    }

    @JsonProperty("destinationDepartmentId")
    public DepartmentId destinationDepartmentId() {
        return this.destinationDepartmentId;
    }
}
