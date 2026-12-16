package com.warehouse.process.infrastructure.adapter.primary.api;

import java.time.Instant;

public record CommunicationLogResponseApi(
        Long id,
        String exchangeType,
        String processType,
        String sourceService,
        String targetService,
        String deviceId,
        Long createdBy,
        String createdByUsername,
        Long updatedBy,
        String updatedByUsername,
        String departmentCode,
        String request,
        String response,
        String contentFormat,
        String outcome,
        String problemCode,
        String faultDescription,
        Instant startedAt,
        Instant finishedAt,
        Instant createdAt,
        Instant updatedAt,
        Long durationMs,
        String traceId) {
}
