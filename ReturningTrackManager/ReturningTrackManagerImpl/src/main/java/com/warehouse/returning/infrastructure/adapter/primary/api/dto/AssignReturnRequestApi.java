package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AssignReturnRequestApi(@NotNull(message = "Assignee is required") @Valid UserIdApi assignedTo) {
}
