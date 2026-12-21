package com.warehouse.returning.infrastructure.adapter.primary.api;

import java.util.UUID;

public record ReturnTokenValidationRequestApi(Long shipmentId, String returnToken, UUID processId) {
}
