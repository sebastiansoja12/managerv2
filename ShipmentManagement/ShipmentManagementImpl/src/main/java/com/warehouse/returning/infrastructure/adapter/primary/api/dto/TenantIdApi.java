package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.constraints.NotNull;

public record TenantIdApi(@NotNull Long value) {
}
