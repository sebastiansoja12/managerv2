package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.unloaded", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetsUnloadedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DepartmentId completionDepartmentId;
    private final List<DeliveryTargetDto> resumedTargets;

    @JsonCreator
    public DeliveryTargetsUnloadedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("completionDepartmentId") final DepartmentId completionDepartmentId,
            @JsonProperty("resumedTargets") final List<DeliveryTargetDto> resumedTargets,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.completionDepartmentId = completionDepartmentId;
        this.resumedTargets = resumedTargets;
    }

    @JsonProperty("completionDepartmentId")
    public DepartmentId completionDepartmentId() {
        return this.completionDepartmentId;
    }

    @JsonProperty("resumedTargets")
    public List<DeliveryTargetDto> resumedTargets() {
        return this.resumedTargets;
    }
}
