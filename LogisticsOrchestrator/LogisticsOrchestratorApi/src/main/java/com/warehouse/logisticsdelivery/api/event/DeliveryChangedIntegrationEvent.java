package com.warehouse.logisticsdelivery.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.commonassets.event.integration.context.OperatorAwareContext;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;
import com.warehouse.logisticsdelivery.api.event.snapshot.DeliveryEventData;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.changed", version = 1, topic = DeliveryTopics.EVENTS)
public class DeliveryChangedIntegrationEvent extends OperatorAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final DeliveryEventData payload;

    private final Instant occurredAt;

    @JsonCreator
    public DeliveryChangedIntegrationEvent(@JsonProperty("payload") final DeliveryEventData deliveryEventData,
                                           @JsonProperty("occurredAt") final Instant occurredAt) {
        this.payload = deliveryEventData;
        this.occurredAt = occurredAt;
    }

    @JsonProperty("payload")
    public DeliveryEventData payload() {
        return payload;
    }

    @JsonProperty("occurredAt")
    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public String eventKey() {
        return this.payload.deliveryId().getId();
    }
}
