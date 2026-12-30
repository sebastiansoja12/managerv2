package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotNull;

public record SignatureIdDto(@NotNull Long value) {
}
