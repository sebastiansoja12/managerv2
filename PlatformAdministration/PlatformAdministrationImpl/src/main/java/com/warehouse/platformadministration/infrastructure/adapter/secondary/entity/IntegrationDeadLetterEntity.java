package com.warehouse.platformadministration.infrastructure.adapter.secondary.entity;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
@Table(name = "integration_dead_letter")
public class IntegrationDeadLetterEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false, length = 36))
    private IntegrationDeadLetterId id;

    @Column(name = "dlt_topic", nullable = false)
    private String dltTopic;

    @Column(name = "dlt_partition", nullable = false)
    private int dltPartition;

    @Column(name = "dlt_offset", nullable = false)
    private long dltOffset;

    @Column(name = "original_topic", nullable = false)
    private String originalTopic;

    @Column(name = "consumer_group", nullable = false)
    private String consumerGroup;

    @Column(name = "event_type")
    private String eventType;

    @Column(name = "message_key")
    private String messageKey;

    @Column(name = "payload", columnDefinition = "text")
    private String payload;

    @Column(name = "headers", nullable = false, columnDefinition = "text")
    private String headers;

    @Column(name = "error_class")
    private String errorClass;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "attempts", nullable = false)
    private int attempts;

    @Column(name = "failed_at", nullable = false)
    private Instant failedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private IntegrationDeadLetterStatus status;

    @Column(name = "resolved_by")
    private String resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected IntegrationDeadLetterEntity() {
    }

    @SuppressWarnings("java:S107")
    public IntegrationDeadLetterEntity(final IntegrationDeadLetterId id, final String dltTopic, final int dltPartition,
                                       final long dltOffset, final String originalTopic, final String consumerGroup,
                                       final String eventType, final String messageKey, final String payload,
                                       final String headers, final String errorClass, final String errorMessage,
                                       final int attempts, final Instant failedAt,
                                       final IntegrationDeadLetterStatus status, final String resolvedBy,
                                       final Instant resolvedAt, final Long version) {
        this.id = id;
        this.dltTopic = dltTopic;
        this.dltPartition = dltPartition;
        this.dltOffset = dltOffset;
        this.originalTopic = originalTopic;
        this.consumerGroup = consumerGroup;
        this.eventType = eventType;
        this.messageKey = messageKey;
        this.payload = payload;
        this.headers = headers;
        this.errorClass = errorClass;
        this.errorMessage = errorMessage;
        this.attempts = attempts;
        this.failedAt = failedAt;
        this.status = status;
        this.resolvedBy = resolvedBy;
        this.resolvedAt = resolvedAt;
        this.version = version;
    }

    public IntegrationDeadLetterId getId() { return id; }
    public String getDltTopic() { return dltTopic; }
    public int getDltPartition() { return dltPartition; }
    public long getDltOffset() { return dltOffset; }
    public String getOriginalTopic() { return originalTopic; }
    public String getConsumerGroup() { return consumerGroup; }
    public String getEventType() { return eventType; }
    public String getMessageKey() { return messageKey; }
    public String getPayload() { return payload; }
    public String getHeaders() { return headers; }
    public String getErrorClass() { return errorClass; }
    public String getErrorMessage() { return errorMessage; }
    public int getAttempts() { return attempts; }
    public Instant getFailedAt() { return failedAt; }
    public IntegrationDeadLetterStatus getStatus() { return status; }
    public String getResolvedBy() { return resolvedBy; }
    public Instant getResolvedAt() { return resolvedAt; }
    public Long getVersion() { return version; }
}
