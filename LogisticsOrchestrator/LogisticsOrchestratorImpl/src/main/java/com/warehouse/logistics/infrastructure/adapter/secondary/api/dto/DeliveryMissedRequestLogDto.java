package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import java.util.List;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryMissedRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryMissedRequestLogDto {

    @XmlElementWrapper(name = "DeliveryMissedDetails")
    @XmlElement(name = "DeliveryMissedDetail")
    private List<DeliveryMissedDetailLogDto> details;

    public DeliveryMissedRequestLogDto() {
    }

    public DeliveryMissedRequestLogDto(final ShipmentMissedCommand command) {
        this.details = command.items().stream().map(DeliveryMissedDetailLogDto::new).toList();
    }
}
