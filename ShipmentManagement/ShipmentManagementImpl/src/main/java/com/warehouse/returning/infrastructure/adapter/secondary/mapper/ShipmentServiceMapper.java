package com.warehouse.returning.infrastructure.adapter.secondary.mapper;

import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.model.ReturnableShipment;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

public class ShipmentServiceMapper {

    public ReturnableShipment map(final ShipmentDetailsDto shipment) {
        return new ReturnableShipment(shipment.shipmentId(),
                shipment.trackingNumber() == null ? null : new TrackingNumber(shipment.trackingNumber()),
                shipment.status(), shipment.relatedShipmentId());
    }

    public ReturnRequestShipment map(final ShipmentReturnRequestDetailsDto details) {
        final ShipmentPartyDto recipient = details.recipient();
        return new ReturnRequestShipment(
                details.shipmentId(),
                details.trackingNumber(),
                details.status(),
                recipient == null ? null : recipient.email(),
                recipient == null ? null : recipient.firstName(),
                recipient == null ? null : recipient.countryCode(),
                details.destinationDepartmentId()
        );
    }
}
