package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AssignCourierApiRequest(@NotNull @Valid SupplierIdDto supplierId,
                                      @Valid VehicleIdDto vehicleId) {
}
