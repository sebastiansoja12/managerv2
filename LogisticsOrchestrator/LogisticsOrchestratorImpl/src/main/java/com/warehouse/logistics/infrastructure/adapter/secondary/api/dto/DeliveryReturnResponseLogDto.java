package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import java.util.List;

import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryReturnResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnResponseLogDto {

    @XmlElementWrapper(name = "DeliveryReturnResponseDetails")
    @XmlElement(name = "DeliveryReturnResponseDetail")
    private List<DeliveryReturnResponseDetailLogDto> details;

    public DeliveryReturnResponseLogDto() {
    }

    public DeliveryReturnResponseLogDto(final ShipmentReturnResult result) {
        this.details = result.details().stream().map(DeliveryReturnResponseDetailLogDto::new).toList();
    }
}
