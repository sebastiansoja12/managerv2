package com.warehouse.process.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.event.integration.context.OperatorAwareContext;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;
import com.warehouse.process.api.event.snapshot.ProcessReadModelData;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "process.read-model.changed", version = 2, topic = ProcessTopics.READ_MODEL_SYNC)
public final class ProcessReadModelChanged extends OperatorAwareContext
        implements IntegrationEvent, IntegrationEventKey {

    private final ProcessReadModelData snapshot;
    private final Instant timestamp;

    @JsonCreator
    public ProcessReadModelChanged(@JsonProperty("snapshot") final ProcessReadModelData snapshot,
                                   @JsonProperty("timestamp") final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    public ProcessReadModelData snapshot() {
        return snapshot;
    }

    public ProcessReadModelData getSnapshot() {
        return snapshot;
    }

    public Instant timestamp() {
        return timestamp;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String eventKey() {
        return String.valueOf(this.snapshot.processId().value());
    }
}
