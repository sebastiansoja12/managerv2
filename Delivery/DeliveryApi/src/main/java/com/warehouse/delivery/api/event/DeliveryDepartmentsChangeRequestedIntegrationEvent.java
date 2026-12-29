package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.departments-change-requested", version = 1, topic = DeliveryTopics.REQUESTS)
public class DeliveryDepartmentsChangeRequestedIntegrationEvent extends DeliveryRequestedIntegrationEvent {

    private final DepartmentId originDepartmentId;
    private final DepartmentId destinationDepartmentId;

    @JsonCreator
    public DeliveryDepartmentsChangeRequestedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("originDepartmentId") final DepartmentId originDepartmentId,
            @JsonProperty("destinationDepartmentId") final DepartmentId destinationDepartmentId,
            @JsonProperty("requestedAt") final Instant requestedAt) {
        super(target, requestedAt);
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
