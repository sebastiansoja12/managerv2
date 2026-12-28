package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.domain.enumeration.CourierAssignmentDateField;

public record AwaitingCourierQuery(DepartmentId targetDepartmentId,
                                   CourierAssignmentDateField dateField,
                                   DeliveryTimeRange range,
                                   DeliveryAssignmentCursor after,
                                   int limit) {
}
