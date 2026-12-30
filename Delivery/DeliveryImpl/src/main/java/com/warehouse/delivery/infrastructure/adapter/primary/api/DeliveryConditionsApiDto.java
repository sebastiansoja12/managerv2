package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DeliveryConditionsApiDto(@NotNull Boolean signatureRequired,
                                       @Size(max = 1000) String instructions,
                                       LocalDateTime plannedAt) {
}
