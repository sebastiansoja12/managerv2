package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import java.util.List;

import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryRejectResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectResponseLogDto {

    @XmlElementWrapper(name = "DeliveryRejectResponseDetails")
    @XmlElement(name = "DeliveryRejectResponseDetail")
    private List<DeliveryRejectResponseDetailLogDto> details;

    public DeliveryRejectResponseLogDto() {
    }

    public DeliveryRejectResponseLogDto(final ShipmentRejectResult result) {
        this.details = result.details().stream().map(DeliveryRejectResponseDetailLogDto::new).toList();
    }
}
