package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryMissedResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryMissedResponseLogDto {

    @XmlElement(name = "Reported")
    private boolean reported;

    public DeliveryMissedResponseLogDto() {
    }

    public DeliveryMissedResponseLogDto(final boolean reported) {
        this.reported = reported;
    }
}
