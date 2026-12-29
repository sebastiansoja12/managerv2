package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotNull;

public record DepartmentIdDto(@NotNull Long value) {
}
