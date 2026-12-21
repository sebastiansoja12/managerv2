package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.application.port.primary.result.LogisticsResponse;
import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;

public interface DeliveryServicePort {

    LogisticsResponse recordAttempt(final LogisticsRequest request, final UserId userId, final DepartmentId departmentId);

    ShipmentCourierAssignment getCourierAssignment(final ShipmentId shipmentId);

    void assignShipmentSupplier(final AssignShipmentSupplierRequest assignShipmentSupplierRequest);
}
