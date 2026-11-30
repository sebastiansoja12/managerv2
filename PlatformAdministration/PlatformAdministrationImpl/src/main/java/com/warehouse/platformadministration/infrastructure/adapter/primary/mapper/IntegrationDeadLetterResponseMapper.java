package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.IntegrationDeadLetterIdDto;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.IntegrationDeadLetterResponse;

public final class IntegrationDeadLetterResponseMapper {

    private IntegrationDeadLetterResponseMapper() {
    }

    public static IntegrationDeadLetterResponse toResponse(final IntegrationDeadLetter deadLetter) {
        return new IntegrationDeadLetterResponse(new IntegrationDeadLetterIdDto(deadLetter.getId().value()),
                deadLetter.getOriginalTopic(), deadLetter.getConsumerGroup(), deadLetter.getEventType(),
                deadLetter.getMessageKey(), deadLetter.getPayload(), deadLetter.getHeaders(),
                deadLetter.getErrorClass(), deadLetter.getErrorMessage(), deadLetter.getAttempts(),
                deadLetter.getFailedAt(), deadLetter.getStatus().name(), deadLetter.getResolvedBy(),
                deadLetter.getResolvedAt());
    }
}
