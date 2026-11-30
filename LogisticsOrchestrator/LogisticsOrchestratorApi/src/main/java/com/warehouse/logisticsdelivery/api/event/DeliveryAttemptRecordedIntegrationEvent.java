package com.warehouse.logisticsdelivery.api.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.snapshot.DeliveryEventData;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.attempt-recorded", version = 1, topic = DeliveryTopics.EVENTS)
public class DeliveryAttemptRecordedIntegrationEvent extends DeliveryChangedIntegrationEvent implements IntegrationEvent {

    @JsonCreator
    public DeliveryAttemptRecordedIntegrationEvent(@JsonProperty("payload") final DeliveryEventData deliveryEventData,
            @JsonProperty("occurredAt") final Instant occurredAt) {
        super(deliveryEventData, occurredAt);
    }
}
