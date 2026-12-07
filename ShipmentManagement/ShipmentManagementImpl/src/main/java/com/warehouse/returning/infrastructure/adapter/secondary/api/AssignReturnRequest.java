package com.warehouse.returning.infrastructure.adapter.secondary.api;

import com.warehouse.commonassets.identificator.UserId;

public record AssignReturnRequest(UserId assignedTo) {
}
