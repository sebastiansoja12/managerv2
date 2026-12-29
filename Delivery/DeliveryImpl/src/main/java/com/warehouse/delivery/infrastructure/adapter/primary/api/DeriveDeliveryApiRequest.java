package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record DeriveDeliveryApiRequest(@NotNull @Valid DeliveryTargetApiDto target,
                                       @NotNull @Valid DeliveryTargetApiDto source,
                                       @Valid DepartmentIdDto destinationDepartmentId,
                                       @NotNull Boolean signatureRequired) {
}
