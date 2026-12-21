package com.warehouse.qrcode.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.domain.model.Shipment;
import com.warehouse.qrcode.application.port.secondary.ShipmentServicePort;
import com.warehouse.qrcode.domain.vo.LabelParty;
import com.warehouse.qrcode.domain.vo.ShipmentDimensions;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDimensionsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

public class ShipmentServiceAdapter implements ShipmentServicePort {

    private final ShipmentApiService shipmentApiService;

    public ShipmentServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public ShipmentId findShipmentId(final TrackingNumber trackingNumber) {
        return new ShipmentId(shipmentApiService.getShipment(trackingNumber).shipmentId().getValue());
    }

    @Override
    public Shipment find(final ShipmentId shipmentId) {
        final ShipmentDocumentDto document = shipmentApiService.getShipmentDocument(shipmentId);
        return new Shipment(
                document.shipmentId(),
                document.trackingNumber() == null ? null : new TrackingNumber(document.trackingNumber()),
                party(document.sender()),
                party(document.recipient()),
                document.weightInKilograms(),
                dimensions(document.dimensions()),
                document.priority(),
                document.serviceLevel());
    }

    private LabelParty party(final ShipmentPartyDto party) {
        if (party == null) {
            return LabelParty.unknown();
        }
        return LabelParty.of(party.firstName(), party.lastName(), party.city(), party.postalCode());
    }

    private ShipmentDimensions dimensions(final ShipmentDimensionsDto dimensions) {
        if (dimensions == null) {
            return null;
        }
        return new ShipmentDimensions(dimensions.length(), dimensions.width(), dimensions.height(), dimensions.unit());
    }
}
