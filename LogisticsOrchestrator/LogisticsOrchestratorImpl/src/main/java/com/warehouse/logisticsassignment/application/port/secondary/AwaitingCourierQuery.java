package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.logisticsassignment.domain.vo.DeliveryTimeRange;

public record AwaitingCourierQuery(DepartmentId destinationDepartmentId,
                                   CourierAssignmentDateField dateField,
                                   DeliveryTimeRange range,
                                   DeliveryAssignmentCursor after,
                                   int limit) {
}
