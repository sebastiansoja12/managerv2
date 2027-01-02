package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;

public record CourierIntake(DeliveryStepId stepId,
                            DeliveryTarget target,
                            DeliveryCarrier courier,
                            DepartmentId departmentId,
                            UserId acceptedBy,
                            LocalDateTime broughtAt) {
}
