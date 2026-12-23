package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotBlank;

public record EraseTenantDataRequest(@NotBlank String confirmation) {
}
