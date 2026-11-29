package com.warehouse.platformadministration.domain.vo;

import java.time.Instant;
import java.util.Map;

/** A dead letter record as read from Kafka, before it becomes an {@code IntegrationDeadLetter}. */
public record CollectedDeadLetter(DeadLetterSource source,
                                  String originalTopic,
                                  String consumerGroup,
                                  String eventType,
                                  String messageKey,
                                  String payload,
                                  Map<String, String> headers,
                                  String errorClass,
                                  String errorMessage,
                                  int attempts,
                                  Instant failedAt) {
}
