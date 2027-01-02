package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SearchCourierIntakesApiRequest(@Min(0) @Max(1_000_000) Integer page,
                                             @Min(1) @Max(100) Integer size,
                                             Long supplierId,
                                             Long departmentId,
                                             DeliveryTargetType targetType,
                                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate broughtFrom,
                                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate broughtTo) {

    private static final int DEFAULT_PAGE_SIZE = 25;

    public SearchCourierIntakesApiRequest {
        page = page == null ? 0 : page;
        size = size == null ? DEFAULT_PAGE_SIZE : size;
    }

    @AssertTrue(message = "Intake date range is invalid")
    public boolean isIntakeRangeValid() {
        return broughtFrom == null || broughtTo == null || !broughtFrom.isAfter(broughtTo);
    }
}
