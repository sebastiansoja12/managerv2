package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;

import java.util.Optional;

public interface DeliveryServicePort {

    ShipmentCourierAssignment getCourierAssignment(final ShipmentId shipmentId);

    Optional<SupplierId> findAssignedCourier(final TrackingNumber trackingNumber);

    void collectShipmentDelivery(final CollectShipmentDeliveryRequest collectShipmentDeliveryRequest);
}
