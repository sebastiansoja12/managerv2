package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;

import java.time.LocalDate;
import java.util.Objects;

public record CourierWorkFilter(DepartmentId departmentId, CourierWorkState state, LocalDate day) {

    public CourierWorkFilter {
        Objects.requireNonNull(departmentId, "Department ID cannot be null");
        Objects.requireNonNull(state, "Courier work state cannot be null");
        Objects.requireNonNull(day, "Day cannot be null");
    }
}
