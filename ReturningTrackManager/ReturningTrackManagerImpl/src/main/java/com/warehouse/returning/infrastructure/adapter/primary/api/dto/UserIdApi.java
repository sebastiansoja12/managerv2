package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.constraints.NotNull;

public record UserIdApi(@NotNull(message = "User ID is required") Long value) {
}
