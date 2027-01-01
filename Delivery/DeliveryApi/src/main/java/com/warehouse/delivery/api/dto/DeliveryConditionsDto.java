package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;

public record DeliveryConditionsDto(boolean signatureRequired, String instructions, LocalDateTime plannedAt) {
}
