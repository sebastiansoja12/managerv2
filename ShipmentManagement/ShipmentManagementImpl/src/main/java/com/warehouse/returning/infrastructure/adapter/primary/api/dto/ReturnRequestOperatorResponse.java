package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.commonassets.identificator.OperatorId;

public record ReturnRequestOperatorResponse(OperatorId operatorId, String name) {
}
