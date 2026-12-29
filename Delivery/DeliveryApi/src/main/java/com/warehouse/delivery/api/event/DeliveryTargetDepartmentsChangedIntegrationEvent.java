package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.departments-changed", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetDepartmentsChangedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DepartmentId originDepartmentId;
    private final DepartmentId destinationDepartmentId;

    @JsonCreator
    public DeliveryTargetDepartmentsChangedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("originDepartmentId") final DepartmentId originDepartmentId,
            @JsonProperty("destinationDepartmentId") final DepartmentId destinationDepartmentId,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
    }

    @JsonProperty("originDepartmentId")
    public DepartmentId originDepartmentId() {
        return this.originDepartmentId;
    }

    @JsonProperty("destinationDepartmentId")
    public DepartmentId destinationDepartmentId() {
        return this.destinationDepartmentId;
    }
}
