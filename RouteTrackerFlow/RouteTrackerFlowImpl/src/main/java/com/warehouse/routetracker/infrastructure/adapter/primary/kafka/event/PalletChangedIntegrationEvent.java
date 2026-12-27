package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot.PalletEventData;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PalletChangedIntegrationEvent(UUID eventId,
                                            String eventType,
                                            Instant occurredAt,
                                            TenantId tenantId,
                                            DepartmentId departmentId,
                                            UserId userId,
                                            PalletEventData payload) {
}
