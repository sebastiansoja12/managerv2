package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.port.secondary.ShipmentRepositoryServicePort;
import com.warehouse.deliveryreturn.domain.vo.DeliverableShipment;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

public class ShipmentRepositoryServiceAdapter implements ShipmentRepositoryServicePort {

    private final ShipmentApiService shipmentApiService;

    public ShipmentRepositoryServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public DeliverableShipment downloadShipment(final ShipmentId shipmentId) {
        final ShipmentDocumentDto shipment = shipmentApiService.getShipmentDocument(shipmentId);
        final ShipmentPartyDto sender = shipment.sender();
        final ShipmentPartyDto recipient = shipment.recipient();
        return new DeliverableShipment(shipment.shipmentId(),
                shipment.trackingNumber() == null ? null : new TrackingNumber(shipment.trackingNumber()),
                sender == null ? null : sender.email(),
                recipient == null ? null : recipient.email());
    }
}
