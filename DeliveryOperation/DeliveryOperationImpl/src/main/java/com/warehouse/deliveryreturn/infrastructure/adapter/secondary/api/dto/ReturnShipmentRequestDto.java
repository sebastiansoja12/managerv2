package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ReturnShipmentRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class ReturnShipmentRequestDto {

    private ShipmentIdDto shipmentId;

    private ShipmentIdDto returnShipmentId;

    public ReturnShipmentRequestDto() {
    }

    public ReturnShipmentRequestDto(final ShipmentIdDto shipmentId, final ShipmentIdDto returnShipmentId) {
        this.shipmentId = shipmentId;
        this.returnShipmentId = returnShipmentId;
    }
}
