package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.DepartmentId;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Optional;

public interface ShipmentServicePort {

    Optional<SourceShipment> findSourceShipment(final ShipmentId shipmentId);

    ShipmentId getShipmentId(final TrackingNumber trackingNumber);

    Optional<ShipmentId> findDerivedShipment(final ShipmentId shipmentId);

    Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId);

    Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId);

    Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds);

    Set<ShipmentId> findCanceled(final Collection<ShipmentId> shipmentIds);

    void markDelivered(final ShipmentId shipmentId, final HandoverReceipt handoverReceipt);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);
}
