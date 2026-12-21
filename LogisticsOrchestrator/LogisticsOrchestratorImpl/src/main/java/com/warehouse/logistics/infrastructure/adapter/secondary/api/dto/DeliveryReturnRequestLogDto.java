package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import java.util.List;

import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryReturnRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnRequestLogDto {

    @XmlElementWrapper(name = "DeliveryReturnDetails")
    @XmlElement(name = "DeliveryReturnDetail")
    private List<DeliveryReturnDetailLogDto> details;

    public DeliveryReturnRequestLogDto() {
    }

    public DeliveryReturnRequestLogDto(final ShipmentReturnCommand command) {
        this.details = command.items().stream().map(DeliveryReturnDetailLogDto::new).toList();
    }
}
