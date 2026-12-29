package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record DeriveDeliveryApiRequest(@NotNull @Valid DeliveryTargetApiDto target,
                                       @NotNull @Valid DeliveryTargetApiDto source,
                                       @NotNull DeliveryDerivationType derivationType,
                                       @Valid DepartmentIdDto destinationDepartmentId,
                                       @NotNull Boolean signatureRequired) {
}
