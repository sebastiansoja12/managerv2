package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSortField;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public record SearchDeliveriesApiRequest(@Min(0) @Max(1_000_000) Integer page,
                                         @Min(1) @Max(100) Integer size,
                                         String text,
                                         List<DeliveryStatus> statuses,
                                         Boolean hideCanceled,
                                         Boolean hideClosed,
                                         List<DeliveryStepStatus> lastStepStatuses,
                                         List<DeliveryAttemptResult> attemptResults,
                                         DeliveryTargetType targetType,
                                         DeliveryMethod method,
                                         Long departmentId,
                                         Long currentDepartmentId,
                                         Boolean missingDestination,
                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
                                         DeliveryReadSortField sort,
                                         SortDirection direction) {

    private static final int DEFAULT_PAGE_SIZE = 25;

    public SearchDeliveriesApiRequest {
        page = page == null ? 0 : page;
        size = size == null ? DEFAULT_PAGE_SIZE : size;
        sort = sort == null ? DeliveryReadSortField.CREATED : sort;
        direction = direction == null ? SortDirection.DESC : direction;
    }

    @AssertTrue(message = "Creation date range is invalid")
    public boolean isCreationRangeValid() {
        return createdFrom == null || createdTo == null || !createdFrom.isAfter(createdTo);
    }
}
