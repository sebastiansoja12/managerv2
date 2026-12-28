package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.attempt-recorded", version = 2, topic = DeliveryTopics.EVENTS)
public class DeliveryAttemptRecordedIntegrationEvent extends DeliveryChangedIntegrationEvent {

    @JsonCreator
    public DeliveryAttemptRecordedIntegrationEvent(@JsonProperty("payload") final DeliveryEventData payload,
                                                   @JsonProperty("occurredAt") final Instant occurredAt) {
        super(payload, occurredAt);
    }
}
