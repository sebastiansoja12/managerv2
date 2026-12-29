package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;

public record DeliveryTargetApiDto(@NotNull DeliveryTargetType type, @NotBlank String id) {
}
