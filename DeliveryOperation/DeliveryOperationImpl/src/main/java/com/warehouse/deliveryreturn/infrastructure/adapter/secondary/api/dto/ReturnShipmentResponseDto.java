package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ReturnShipmentResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ReturnShipmentResponseDto {

    private ShipmentIdDto newShipmentId;

    private String newTrackingNumber;

    public ReturnShipmentResponseDto() {
    }

    public ReturnShipmentResponseDto(final ShipmentIdDto newShipmentId, final String newTrackingNumber) {
        this.newShipmentId = newShipmentId;
        this.newTrackingNumber = newTrackingNumber;
    }
}
