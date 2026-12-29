package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.event.integration.context.TenantAwareContext;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

public abstract class DeliveryTargetIntegrationEvent extends TenantAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final DeliveryTargetDto target;
    private final Instant reportedAt;

    protected DeliveryTargetIntegrationEvent(final DeliveryTargetDto target, final Instant reportedAt) {
        this.target = target;
        this.reportedAt = reportedAt.truncatedTo(ChronoUnit.MICROS);
    }

    @JsonProperty("target")
    public DeliveryTargetDto target() {
        return this.target;
    }

    @JsonProperty("reportedAt")
    public Instant reportedAt() {
        return this.reportedAt;
    }

    @Override
    public String eventKey() {
        return this.target.id();
    }
}
