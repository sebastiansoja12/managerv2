package com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity;

import java.time.Instant;
import java.util.Map;

import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxEventStatus;
import com.warehouse.eventoutbox.integration.model.EventId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "integration_event_outbox")
public class OutboxEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sequence_number", nullable = false)
    private Long sequenceNumber;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "event_id", nullable = false, unique = true, length = 36))
    private EventId eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "event_version", nullable = false)
    private int eventVersion;

    @Column(name = "topic", nullable = false)
    private String topic;

    @Column(name = "message_key")
    private String messageKey;

    @Column(name = "payload", nullable = false, columnDefinition = "text")
    private String payload;

    @Convert(converter = OutboxEventHeadersConverter.class)
    @Column(name = "headers", nullable = false, columnDefinition = "text")
    private Map<String, String> headers;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private OutboxEventStatus status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected OutboxEventEntity() {
    }

    private OutboxEventEntity(final Long sequenceNumber,
                              final EventId eventId,
                              final String eventType,
                              final int eventVersion,
                              final String topic,
                              final String messageKey,
                              final String payload,
                              final Map<String, String> headers,
                              final Instant occurredAt,
                              final OutboxEventStatus status,
                              final int attemptCount,
                              final Instant nextAttemptAt,
                              final String lastError,
                              final Instant publishedAt) {
        this.sequenceNumber = sequenceNumber;
        this.eventId = eventId;
        this.eventType = eventType;
        this.eventVersion = eventVersion;
        this.topic = topic;
        this.messageKey = messageKey;
        this.payload = payload;
        this.headers = headers;
        this.occurredAt = occurredAt;
        this.status = status;
        this.attemptCount = attemptCount;
        this.nextAttemptAt = nextAttemptAt;
        this.lastError = lastError;
        this.publishedAt = publishedAt;
    }

    public static OutboxEventEntityBuilder builder() {
        return new OutboxEventEntityBuilder();
    }

    public OutboxEventEntityBuilder toBuilder() {
        return new OutboxEventEntityBuilder()
                .sequenceNumber(this.sequenceNumber)
                .eventId(this.eventId)
                .eventType(this.eventType)
                .eventVersion(this.eventVersion)
                .topic(this.topic)
                .messageKey(this.messageKey)
                .payload(this.payload)
                .headers(this.headers)
                .occurredAt(this.occurredAt)
                .status(this.status)
                .attemptCount(this.attemptCount)
                .nextAttemptAt(this.nextAttemptAt)
                .lastError(this.lastError)
                .publishedAt(this.publishedAt);
    }

    public Long getSequenceNumber() {
        return sequenceNumber;
    }

    public EventId getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public int getEventVersion() {
        return eventVersion;
    }

    public String getTopic() {
        return topic;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public String getPayload() {
        return payload;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public OutboxEventStatus getStatus() {
        return status;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public static class OutboxEventEntityBuilder {

        private Long sequenceNumber;
        private EventId eventId;
        private String eventType;
        private int eventVersion;
        private String topic;
        private String messageKey;
        private String payload;
        private Map<String, String> headers;
        private Instant occurredAt;
        private OutboxEventStatus status;
        private int attemptCount;
        private Instant nextAttemptAt;
        private String lastError;
        private Instant publishedAt;

        OutboxEventEntityBuilder() {
        }

        public OutboxEventEntityBuilder sequenceNumber(final Long sequenceNumber) {
            this.sequenceNumber = sequenceNumber;
            return this;
        }

        public OutboxEventEntityBuilder eventId(final EventId eventId) {
            this.eventId = eventId;
            return this;
        }

        public OutboxEventEntityBuilder eventType(final String eventType) {
            this.eventType = eventType;
            return this;
        }

        public OutboxEventEntityBuilder eventVersion(final int eventVersion) {
            this.eventVersion = eventVersion;
            return this;
        }

        public OutboxEventEntityBuilder topic(final String topic) {
            this.topic = topic;
            return this;
        }

        public OutboxEventEntityBuilder messageKey(final String messageKey) {
            this.messageKey = messageKey;
            return this;
        }

        public OutboxEventEntityBuilder payload(final String payload) {
            this.payload = payload;
            return this;
        }

        public OutboxEventEntityBuilder headers(final Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public OutboxEventEntityBuilder occurredAt(final Instant occurredAt) {
            this.occurredAt = occurredAt;
            return this;
        }

        public OutboxEventEntityBuilder status(final OutboxEventStatus status) {
            this.status = status;
            return this;
        }

        public OutboxEventEntityBuilder attemptCount(final int attemptCount) {
            this.attemptCount = attemptCount;
            return this;
        }

        public OutboxEventEntityBuilder nextAttemptAt(final Instant nextAttemptAt) {
            this.nextAttemptAt = nextAttemptAt;
            return this;
        }

        public OutboxEventEntityBuilder lastError(final String lastError) {
            this.lastError = lastError;
            return this;
        }

        public OutboxEventEntityBuilder publishedAt(final Instant publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public OutboxEventEntity build() {
            return new OutboxEventEntity(sequenceNumber, eventId, eventType, eventVersion, topic, messageKey, payload, headers, occurredAt, status, attemptCount, nextAttemptAt, lastError, publishedAt);
        }
    }
}
