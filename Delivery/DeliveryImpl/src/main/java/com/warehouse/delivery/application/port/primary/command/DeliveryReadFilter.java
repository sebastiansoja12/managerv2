package com.warehouse.delivery.application.port.primary.command;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import java.time.LocalDate;
import java.util.List;

public record DeliveryReadFilter(List<DeliveryTarget> targets,
                                 String text,
                                 List<DeliveryStatus> statuses,
                                 boolean hideCanceled,
                                 boolean hideClosed,
                                 List<DeliveryStepStatus> lastStepStatuses,
                                 List<DeliveryAttemptResult> attemptResults,
                                 DeliveryTargetType targetType,
                                 DeliveryMethod method,
                                 DepartmentId departmentId,
                                 DepartmentId currentDepartmentId,
                                 boolean missingDestination,
                                 LocalDate createdFrom,
                                 LocalDate createdTo) {

    public DeliveryReadFilter {
        targets = targets == null ? List.of() : List.copyOf(targets);
        statuses = statuses == null ? List.of() : List.copyOf(statuses);
        lastStepStatuses = lastStepStatuses == null ? List.of() : List.copyOf(lastStepStatuses);
        attemptResults = attemptResults == null ? List.of() : List.copyOf(attemptResults);
        text = text == null || text.isBlank() ? null : text.trim();
    }

    public static DeliveryReadFilter none() {
        return new DeliveryReadFilter(List.of(), null, List.of(), false, false, List.of(), List.of(), null, null,
                null, null, false, null, null);
    }
}
