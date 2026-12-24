package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotNull;

public record ChangeTenantPaymentsRequest(@NotNull Boolean paymentsEnabled) {
}
