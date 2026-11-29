package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

import java.time.Instant;
import java.util.Map;

public record IntegrationDeadLetterResponse(IntegrationDeadLetterIdDto id,
                                            String originalTopic,
                                            String consumerGroup,
                                            String eventType,
                                            String messageKey,
                                            String payload,
                                            Map<String, String> headers,
                                            String errorClass,
                                            String errorMessage,
                                            int attempts,
                                            Instant failedAt,
                                            String status,
                                            String resolvedBy,
                                            Instant resolvedAt) {
}
