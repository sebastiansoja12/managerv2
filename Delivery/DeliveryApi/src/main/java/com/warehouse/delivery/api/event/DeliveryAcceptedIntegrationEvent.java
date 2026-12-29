package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.accepted", version = 2, topic = DeliveryTopics.EVENTS)
public class DeliveryAcceptedIntegrationEvent extends DeliveryChangedIntegrationEvent {

    @JsonCreator
    public DeliveryAcceptedIntegrationEvent(@JsonProperty("payload") final DeliveryEventData payload,
                                            @JsonProperty("occurredAt") final Instant occurredAt) {
        super(payload, occurredAt);
    }
}
