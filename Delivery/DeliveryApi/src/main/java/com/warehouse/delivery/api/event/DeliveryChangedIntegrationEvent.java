package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.event.integration.context.TenantAwareContext;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

public abstract class DeliveryChangedIntegrationEvent extends TenantAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final DeliveryEventData payload;

    private final Instant occurredAt;

    protected DeliveryChangedIntegrationEvent(final DeliveryEventData payload, final Instant occurredAt) {
        this.payload = payload;
        this.occurredAt = occurredAt;
    }

    @JsonProperty("payload")
    public DeliveryEventData payload() {
        return this.payload;
    }

    @JsonProperty("occurredAt")
    public Instant occurredAt() {
        return this.occurredAt;
    }

    @Override
    public String eventKey() {
        return this.payload.deliveryId().getId();
    }
}
