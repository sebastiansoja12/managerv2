package com.warehouse.pallet.infrastructure.adapter.secondary.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.TenantId;

public record PalletChangedIntegrationEvent(UUID eventId,
                                            String eventType,
                                            int version,
                                            @JsonFormat(shape = JsonFormat.Shape.STRING) Instant occurredAt,
                                            TenantId tenantId,
                                            DepartmentId departmentId,
                                            UserId userId,
                                            PalletEventData payload) {
}
