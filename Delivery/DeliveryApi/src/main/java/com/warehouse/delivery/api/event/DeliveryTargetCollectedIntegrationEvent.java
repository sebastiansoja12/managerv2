package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.collected", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetCollectedIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final SupplierId supplierId;
    private final VehicleId vehicleId;

    @JsonCreator
    public DeliveryTargetCollectedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("supplierId") final SupplierId supplierId,
            @JsonProperty("vehicleId") final VehicleId vehicleId,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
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
