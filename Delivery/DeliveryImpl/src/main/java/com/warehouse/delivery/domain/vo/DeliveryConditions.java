package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

public record DeliveryConditions(boolean signatureRequired, DeliveryInstruction instructions,
                                 LocalDateTime plannedAt) {
}
