package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.application.port.primary.result.LogisticsResponse;
import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.UserId;

import java.util.Optional;

public interface DeliveryServicePort {

    LogisticsResponse recordAttempt(final LogisticsRequest request, final UserId userId, final DepartmentId departmentId);

    ShipmentCourierAssignment getCourierAssignment(final ShipmentId shipmentId);

    Optional<SupplierId> findAssignedCourier(final TrackingNumber trackingNumber);

    void collectShipmentDelivery(final CollectShipmentDeliveryRequest collectShipmentDeliveryRequest);
}
