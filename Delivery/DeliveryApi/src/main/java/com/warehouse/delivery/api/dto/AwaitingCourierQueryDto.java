package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.commonassets.identificator.DepartmentId;

public record AwaitingCourierQueryDto(DepartmentId destinationDepartmentId,
                                      CourierAssignmentDateField dateField,
                                      LocalDateTime fromInclusive,
                                      LocalDateTime toExclusive,
                                      AssignmentPositionDto after,
                                      int limit) {
}
