package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.unloaded", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetsUnloadedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final DepartmentId completionDepartmentId;
    private final List<DeliveryTargetDto> resumedTargets;
    private final SupplierId supplierId;
    private final VehicleId vehicleId;

    @JsonCreator
    public DeliveryTargetsUnloadedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("completionDepartmentId") final DepartmentId completionDepartmentId,
            @JsonProperty("resumedTargets") final List<DeliveryTargetDto> resumedTargets,
            @JsonProperty("supplierId") final SupplierId supplierId,
            @JsonProperty("vehicleId") final VehicleId vehicleId,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.completionDepartmentId = completionDepartmentId;
        this.resumedTargets = resumedTargets;
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
    }

    @JsonProperty("completionDepartmentId")
    public DepartmentId completionDepartmentId() {
        return this.completionDepartmentId;
    }

    @JsonProperty("resumedTargets")
    public List<DeliveryTargetDto> resumedTargets() {
        return this.resumedTargets;
    }

    @JsonProperty("supplierId")
    public SupplierId supplierId() {
        return this.supplierId;
    }

    @JsonProperty("vehicleId")
    public VehicleId vehicleId() {
        return this.vehicleId;
    }
}
