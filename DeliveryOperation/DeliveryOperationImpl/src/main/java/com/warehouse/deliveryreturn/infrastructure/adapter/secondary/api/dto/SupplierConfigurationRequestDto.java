package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "SupplierConfigurationRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class SupplierConfigurationRequestDto {

    private Long userId;

    public SupplierConfigurationRequestDto() {
    }

    public SupplierConfigurationRequestDto(final Long userId) {
        this.userId = userId;
    }
}
