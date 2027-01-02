package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.shipment.domain.vo.HandoverReceipt;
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
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.ShipmentNotFoundException;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

public class ShipmentLogisticsApiServiceAdapter implements ShipmentLogisticsApiService {

    private final ShipmentPort shipmentPort;
    private final ShipmentApiServiceMapper mapper;

    public ShipmentLogisticsApiServiceAdapter(final ShipmentPort shipmentPort, final ShipmentApiServiceMapper mapper) {
        this.shipmentPort = shipmentPort;
        this.mapper = mapper;
    }

    @Override
    public ShipmentDetailsDto getShipment(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.loadShipment(shipmentId));
    }

    @Override
    public ShipmentDetailsDto getShipment(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.loadShipment(trackingNumber));
    }

    @Override
    public Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber) {
        try {
            return Optional.of(shipmentPort.findShipmentId(trackingNumber));
        } catch (final ShipmentNotFoundException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadRecipientPostalCodes(shipmentIds);
    }

    @Override
    public Set<ShipmentId> findCanceledShipmentIds(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadCanceledShipmentIds(shipmentIds);
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadTrackingNumbers(shipmentIds);
    }

    @Override
    public ShipmentDetailsDto acceptShipmentInDepartment(final TrackingNumber trackingNumber,
                                                         final SupplierId supplierId,
                                                         final VehicleId vehicleId) {
        return mapper.map(shipmentPort.acceptShipmentInDepartment(trackingNumber, supplierId, vehicleId));
    }

    @Override
    public ShipmentDetailsDto sendShipmentOutForDelivery(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.sendShipmentOutForDelivery(trackingNumber));
    }

    @Override
    public Optional<SourceShipmentDto> findSourceShipment(final ShipmentId shipmentId) {
        return shipmentPort.findSourceShipment(shipmentId).map(mapper::mapSourceShipment);
    }

    @Override
    public void markDelivered(final ShipmentId shipmentId) {
        shipmentPort.markDelivered(shipmentId);
    }

    @Override
    public void markDelivered(final ShipmentId shipmentId, final HandoverReceiptDto handoverReceipt) {
        shipmentPort.markDelivered(shipmentId, handoverReceipt == null ? null
                : new HandoverReceipt(handoverReceipt.handoverPlace(), handoverReceipt.receivedBy(),
                        handoverReceipt.note()));
    }

    @Override
    public Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId) {
        return shipmentPort.resolveDestinationDepartment(shipmentId);
    }
}
