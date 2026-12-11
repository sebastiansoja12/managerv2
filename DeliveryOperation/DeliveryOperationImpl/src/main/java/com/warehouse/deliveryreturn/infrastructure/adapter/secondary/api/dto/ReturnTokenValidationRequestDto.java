package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.UUID;

public record ReturnTokenValidationRequestDto(Long shipmentId, String returnToken, UUID processId) {
}
