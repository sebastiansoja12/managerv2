package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import java.util.List;

import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryRejectRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectRequestLogDto {

    @XmlElementWrapper(name = "DeliveryRejectDetails")
    @XmlElement(name = "DeliveryRejectDetail")
    private List<DeliveryRejectDetailLogDto> details;

    public DeliveryRejectRequestLogDto() {
    }

    public DeliveryRejectRequestLogDto(final ShipmentRejectCommand command) {
        this.details = command.items().stream().map(DeliveryRejectDetailLogDto::new).toList();
    }
}
