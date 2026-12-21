package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.shipment.infrastructure.dto.HandoverReceiptDto;
import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsdelivery.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.SourceShipment;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryDerivationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Optional;

public class ShipmentServiceAdapter implements ShipmentServicePort {

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    public ShipmentServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
    }

    @Override
    public ShipmentId getShipmentId(final TrackingNumber trackingNumber) {
        return this.shipmentLogisticsApiService.getShipment(trackingNumber).shipmentId();
    }

    @Override
    public Optional<SourceShipment> findSourceShipment(final ShipmentId shipmentId) {
        return this.shipmentLogisticsApiService.findSourceShipment(shipmentId)
                .map(sourceShipment -> new SourceShipment(sourceShipment.shipmentId(),
                        derivationType(sourceShipment.shipmentStatus())));
    }

    @Override
    public Optional<ShipmentId> findDerivedShipment(final ShipmentId shipmentId) {
        return Optional.ofNullable(this.shipmentLogisticsApiService.getShipment(shipmentId))
                .map(ShipmentDetailsDto::relatedShipmentId);
    }

    @Override
    public Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId) {
        return this.shipmentLogisticsApiService.resolveDerivedDestinationDepartment(derivedShipmentId);
    }

    @Override
    public Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId) {
        return this.shipmentLogisticsApiService.resolveDestinationDepartment(shipmentId);
    }

    @Override
    public Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds) {
        return shipmentIds.isEmpty() ? Map.of() : this.shipmentLogisticsApiService.findRecipientPostalCodes(shipmentIds);
    }

    @Override
    public Set<ShipmentId> findCanceled(final Collection<ShipmentId> shipmentIds) {
        return shipmentIds.isEmpty() ? Set.of() : this.shipmentLogisticsApiService.findCanceledShipmentIds(shipmentIds);
    }

    @Override
    public void markDelivered(final ShipmentId shipmentId, final HandoverReceipt handoverReceipt) {
        this.shipmentLogisticsApiService.markDelivered(shipmentId, handoverReceipt == null ? null
                : new HandoverReceiptDto(handoverReceipt.handoverPlace(), handoverReceipt.receivedBy(),
                        handoverReceipt.note()));
    }

    private DeliveryDerivationType derivationType(final ShipmentStatus sourceShipmentStatus) {
        return switch (sourceShipmentStatus) {
            case RETURN, DELIVERY -> DeliveryDerivationType.RETURN;
            case REDIRECT -> DeliveryDerivationType.REDIRECT;
            default -> DeliveryDerivationType.SPLIT;
        };
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return shipmentIds.isEmpty() ? Map.of() : this.shipmentLogisticsApiService.findTrackingNumbers(shipmentIds);
    }
}
