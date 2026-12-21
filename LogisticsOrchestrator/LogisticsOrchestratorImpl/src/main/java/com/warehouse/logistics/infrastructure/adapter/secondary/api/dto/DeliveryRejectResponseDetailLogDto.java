package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import com.warehouse.logistics.application.port.primary.result.ShipmentRejectDetail;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectResponseDetailLogDto {

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "NewTrackingNumber")
    private String newTrackingNumber;

    @XmlElement(name = "Success")
    private boolean success;

    @XmlElement(name = "ErrorMessage")
    private String errorMessage;

    public DeliveryRejectResponseDetailLogDto() {
    }

    public DeliveryRejectResponseDetailLogDto(final ShipmentRejectDetail detail) {
        this.trackingNumber = detail.trackingNumber() == null ? null : detail.trackingNumber().value();
        this.newTrackingNumber = detail.newTrackingNumber() == null ? null : detail.newTrackingNumber().value();
        this.success = detail.success();
        this.errorMessage = detail.errorMessage();
    }
}
