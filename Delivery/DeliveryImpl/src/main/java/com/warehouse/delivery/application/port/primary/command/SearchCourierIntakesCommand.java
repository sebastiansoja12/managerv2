package com.warehouse.delivery.application.port.primary.command;

import java.time.LocalDate;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;

public record SearchCourierIntakesCommand(int page,
                                          int size,
                                          SupplierId supplierId,
                                          DepartmentId departmentId,
                                          DeliveryTargetType targetType,
                                          LocalDate broughtFrom,
                                          LocalDate broughtTo) {
}
