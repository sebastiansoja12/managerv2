package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotNull;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;

public record CorrectAttemptResultApiRequest(@NotNull DeliveryAttemptResult result) {
}
