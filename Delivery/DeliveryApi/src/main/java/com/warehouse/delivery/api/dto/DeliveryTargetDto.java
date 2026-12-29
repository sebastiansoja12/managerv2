package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;

public record DeliveryTargetDto(DeliveryTargetType type, String id) {
}
