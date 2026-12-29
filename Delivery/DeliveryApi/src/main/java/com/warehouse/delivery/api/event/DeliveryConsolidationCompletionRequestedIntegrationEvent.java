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
@IntegrationEventType(value = "delivery.consolidation-completion-requested", version = 1, topic = DeliveryTopics.REQUESTS)
public class DeliveryConsolidationCompletionRequestedIntegrationEvent extends DeliveryRequestedIntegrationEvent {

    private final DepartmentId departmentId;
    private final List<DeliveryTargetDto> resumedTargets;

    @JsonCreator
    public DeliveryConsolidationCompletionRequestedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("departmentId") final DepartmentId departmentId,
            @JsonProperty("resumedTargets") final List<DeliveryTargetDto> resumedTargets,
            @JsonProperty("requestedAt") final Instant requestedAt) {
        super(target, requestedAt);
        this.departmentId = departmentId;
        this.resumedTargets = resumedTargets;
    }

    @JsonProperty("departmentId")
    public DepartmentId departmentId() {
        return this.departmentId;
    }

    @JsonProperty("resumedTargets")
    public List<DeliveryTargetDto> resumedTargets() {
        return this.resumedTargets;
    }
}
