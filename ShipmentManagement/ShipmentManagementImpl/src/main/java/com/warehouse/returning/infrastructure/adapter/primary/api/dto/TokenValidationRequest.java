package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returning.domain.vo.ReturnToken;
import jakarta.validation.constraints.NotNull;

public record TokenValidationRequest(@NotNull ShipmentId shipmentId, @NotNull ReturnToken returnToken) {
}
