package com.warehouse.platformadministration.domain.model;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.exception.IntegrationDeadLetterAlreadyResolvedException;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;

import java.time.Instant;
import java.util.Map;

/**
 * An integration event a listener group gave up on after its retries. The platform owner retries it (only that
 * group processes it again) or discards it.
 */
public class IntegrationDeadLetter {

    private final IntegrationDeadLetterId id;
    private final DeadLetterSource source;
    private final String originalTopic;
    private final String consumerGroup;
    private final String eventType;
    private final String messageKey;
    private final String payload;
    private final Map<String, String> headers;
    private final String errorClass;
    private final String errorMessage;
    private final int attempts;
    private final Instant failedAt;
    private IntegrationDeadLetterStatus status;
    private String resolvedBy;
    private Instant resolvedAt;
    private final Long version;

    public IntegrationDeadLetter(final IntegrationDeadLetterId id,
                                 final DeadLetterSource source,
                                 final String originalTopic,
                                 final String consumerGroup,
                                 final String eventType,
                                 final String messageKey,
                                 final String payload,
                                 final Map<String, String> headers,
                                 final String errorClass,
                                 final String errorMessage,
                                 final int attempts,
                                 final Instant failedAt,
                                 final IntegrationDeadLetterStatus status,
                                 final String resolvedBy,
                                 final Instant resolvedAt,
                                 final Long version) {
        this.id = id;
        this.source = source;
        this.originalTopic = originalTopic;
        this.consumerGroup = consumerGroup;
        this.eventType = eventType;
        this.messageKey = messageKey;
        this.payload = payload;
        this.headers = Map.copyOf(headers);
        this.errorClass = errorClass;
        this.errorMessage = errorMessage;
        this.attempts = attempts;
        this.failedAt = failedAt;
        this.status = status;
        this.resolvedBy = resolvedBy;
        this.resolvedAt = resolvedAt;
        this.version = version;
    }

    public void markRetried(final String actor, final Instant now) {
        resolve(IntegrationDeadLetterStatus.RETRIED, actor, now);
    }

    public void discard(final String actor, final Instant now) {
        resolve(IntegrationDeadLetterStatus.DISCARDED, actor, now);
    }

    private void resolve(final IntegrationDeadLetterStatus resolution, final String actor, final Instant now) {
        if (this.status != IntegrationDeadLetterStatus.NEW) {
            throw new IntegrationDeadLetterAlreadyResolvedException(this.id, this.status);
        }
        this.status = resolution;
        this.resolvedBy = actor;
        this.resolvedAt = now;
    }

    public IntegrationDeadLetterId getId() {
        return id;
    }

    public DeadLetterSource getSource() {
        return source;
    }

    public String getOriginalTopic() {
        return originalTopic;
    }

    public String getConsumerGroup() {
        return consumerGroup;
    }

    public String getEventType() {
        return eventType;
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

    public String getErrorClass() {
        return errorClass;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getAttempts() {
        return attempts;
    }

    public Instant getFailedAt() {
        return failedAt;
    }

    public IntegrationDeadLetterStatus getStatus() {
        return status;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public Long getVersion() {
        return version;
    }
}
