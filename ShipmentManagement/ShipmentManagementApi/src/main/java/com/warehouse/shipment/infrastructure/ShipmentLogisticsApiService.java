package com.warehouse.shipment.infrastructure;

import com.warehouse.shipment.infrastructure.dto.HandoverReceiptDto;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

public interface ShipmentLogisticsApiService {

    ShipmentDetailsDto getShipment(final ShipmentId shipmentId);

    ShipmentDetailsDto getShipment(final TrackingNumber trackingNumber);

    Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber);

    Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds);

    Set<ShipmentId> findCanceledShipmentIds(final Collection<ShipmentId> shipmentIds);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    ShipmentDetailsDto acceptShipmentInDepartment(final TrackingNumber trackingNumber, final SupplierId supplierId,
                                                  final VehicleId vehicleId);

    ShipmentDetailsDto sendShipmentOutForDelivery(final TrackingNumber trackingNumber);

    Optional<SourceShipmentDto> findSourceShipment(final ShipmentId shipmentId);

    void markDelivered(final ShipmentId shipmentId);

    void markDelivered(final ShipmentId shipmentId, final HandoverReceiptDto handoverReceipt);

    Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId);
}
