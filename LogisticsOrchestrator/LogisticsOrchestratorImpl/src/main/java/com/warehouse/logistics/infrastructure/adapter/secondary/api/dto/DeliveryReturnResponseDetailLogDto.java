package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnResponseDetailLogDto {

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "NewTrackingNumber")
    private String newTrackingNumber;

    @XmlElement(name = "UpdateStatus")
    private UpdateStatus updateStatus;

    @XmlElement(name = "ErrorMessage")
    private String errorMessage;

    public DeliveryReturnResponseDetailLogDto() {
    }

    public DeliveryReturnResponseDetailLogDto(final ShipmentReturnDetail detail) {
        this.trackingNumber = detail.trackingNumber() == null ? null : detail.trackingNumber().value();
        this.newTrackingNumber = detail.newTrackingNumber() == null ? null : detail.newTrackingNumber().value();
        this.updateStatus = detail.updateStatus();
        this.errorMessage = detail.errorMessage();
    }
}
