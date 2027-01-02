package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

public record CourierIntakeApiDto(DeliveryStepIdDto id,
                                  DeliveryTargetApiDto target,
                                  DeliveryCarrierApiDto courier,
                                  DepartmentIdDto departmentId,
                                  UserIdDto acceptedBy,
                                  LocalDateTime broughtAt) {
}
