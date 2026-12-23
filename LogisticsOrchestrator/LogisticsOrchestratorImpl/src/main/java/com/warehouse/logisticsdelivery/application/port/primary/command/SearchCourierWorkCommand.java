package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;

public record SearchCourierWorkCommand(DepartmentId departmentId, SupplierId supplierId, CourierWorkState state,
                                       int page, int size) {
}
