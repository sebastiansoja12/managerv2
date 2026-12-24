package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.time.LocalDate;

public record TenantSubscriptionApiResponse(TenantId tenantId,
                                              String plan,
                                              LocalDate startDate,
                                              LocalDate endDate,
                                              String status,
                                              String updatedBy,
                                              Instant updatedAt) {
}
