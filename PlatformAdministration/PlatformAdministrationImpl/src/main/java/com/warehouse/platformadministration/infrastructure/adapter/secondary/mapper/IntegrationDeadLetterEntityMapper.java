package com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper;

import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.IntegrationDeadLetterEntity;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

public class IntegrationDeadLetterEntityMapper {

    private static final TypeReference<Map<String, String>> HEADERS = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;

    public IntegrationDeadLetterEntityMapper(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public IntegrationDeadLetterEntity toEntity(final IntegrationDeadLetter deadLetter) {
        return new IntegrationDeadLetterEntity(deadLetter.getId(), deadLetter.getSource().topic(),
                deadLetter.getSource().partition(), deadLetter.getSource().offset(), deadLetter.getOriginalTopic(),
                deadLetter.getConsumerGroup(), deadLetter.getEventType(), deadLetter.getMessageKey(),
                deadLetter.getPayload(), objectMapper.writeValueAsString(deadLetter.getHeaders()),
                deadLetter.getErrorClass(), deadLetter.getErrorMessage(), deadLetter.getAttempts(),
                deadLetter.getFailedAt(), deadLetter.getStatus(), deadLetter.getResolvedBy(),
                deadLetter.getResolvedAt(), deadLetter.getVersion());
    }

    public IntegrationDeadLetter toModel(final IntegrationDeadLetterEntity entity) {
        return new IntegrationDeadLetter(entity.getId(),
                new DeadLetterSource(entity.getDltTopic(), entity.getDltPartition(), entity.getDltOffset()),
                entity.getOriginalTopic(), entity.getConsumerGroup(), entity.getEventType(), entity.getMessageKey(),
                entity.getPayload(), objectMapper.readValue(entity.getHeaders(), HEADERS), entity.getErrorClass(),
                entity.getErrorMessage(), entity.getAttempts(), entity.getFailedAt(), entity.getStatus(),
                entity.getResolvedBy(), entity.getResolvedAt(), entity.getVersion());
    }
}
