package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

public record DeliveryConditionsApiDto(boolean signatureRequired,
                                       String instructions,
                                       LocalDateTime plannedAt) {
}
