package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.commonassets.identificator.UserId;
import jakarta.validation.constraints.NotNull;

public record AssignReturnRequest(@NotNull UserId assignedTo) {
}
