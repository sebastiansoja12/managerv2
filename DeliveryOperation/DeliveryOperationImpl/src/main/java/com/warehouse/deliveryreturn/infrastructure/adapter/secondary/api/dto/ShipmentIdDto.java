package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class ShipmentIdDto {
    private Long value;

    public ShipmentIdDto() {
    }

    public ShipmentIdDto(final Long value) {
        this.value = value;
    }

    public Long getValue() {
        return value;
    }
}
