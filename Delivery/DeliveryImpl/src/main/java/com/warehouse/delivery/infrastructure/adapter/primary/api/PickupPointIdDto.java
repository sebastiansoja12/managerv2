package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record PickupPointIdDto(@NotNull UUID value) {
}
