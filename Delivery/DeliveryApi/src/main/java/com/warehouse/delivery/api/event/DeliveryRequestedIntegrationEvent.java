package com.warehouse.delivery.api.event;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.event.integration.context.TenantAwareContext;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

public abstract class DeliveryRequestedIntegrationEvent extends TenantAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final DeliveryTargetDto target;
    private final Instant requestedAt;

    protected DeliveryRequestedIntegrationEvent(final DeliveryTargetDto target, final Instant requestedAt) {
        this.target = target;
        this.requestedAt = requestedAt.truncatedTo(ChronoUnit.MICROS);
    }

    @JsonProperty("target")
    public DeliveryTargetDto target() {
        return this.target;
    }

    @JsonProperty("requestedAt")
    public Instant requestedAt() {
        return this.requestedAt;
    }

    @Override
    public String eventKey() {
        return this.target.id();
    }
}
