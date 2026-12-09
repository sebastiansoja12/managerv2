package com.warehouse.returning.infrastructure.adapter.secondary.entity;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.model.BelongsToOperator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "returning.ReturnConsumedEventEntity")
@Table(name = "return_consumed_event")
public class ReturnConsumedEventEntity extends BelongsToOperator {

    @Id
    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "consumed_at", nullable = false)
    private Instant consumedAt;

    protected ReturnConsumedEventEntity() {
    }

    public ReturnConsumedEventEntity(final UUID eventId, final Instant consumedAt) {
        this.eventId = eventId;
        this.consumedAt = consumedAt;
    }

    public UUID getEventId() {
        return eventId;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }
}
