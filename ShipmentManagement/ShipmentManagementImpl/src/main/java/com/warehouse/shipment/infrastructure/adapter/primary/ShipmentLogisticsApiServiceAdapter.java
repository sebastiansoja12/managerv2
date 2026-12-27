package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.ShipmentNotFoundException;
import com.warehouse.shipment.infrastructure.dto.HandoverReceiptDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
			final SupplierCode deliveringSupplierCode) {
        final ShipmentResult result = shipmentPort.acceptShipmentInDepartment(trackingNumber, deliveringSupplierCode);
        return mapper.map(result);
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

    @Override
    public Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId) {
        return shipmentPort.resolveDerivedDestinationDepartment(derivedShipmentId);
    }
}
