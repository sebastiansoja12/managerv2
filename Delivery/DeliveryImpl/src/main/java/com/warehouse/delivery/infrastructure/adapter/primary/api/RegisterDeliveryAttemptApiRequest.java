package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;

public record RegisterDeliveryAttemptApiRequest(@NotNull DeliveryAttemptResult result,
                                                @Size(max = 1000) String comment) {
}
