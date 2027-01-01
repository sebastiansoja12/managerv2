package com.warehouse.delivery.application.port.primary.command;

import java.time.LocalDate;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.identificator.DepartmentId;

public record CourierWorkFilter(DepartmentId departmentId, CourierWorkState state, LocalDate day) {
}
