package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.Map;
import java.util.TreeMap;

import com.warehouse.supplier.api.dto.SupplierConfigurationDto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "SupplierConfigurationResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class SupplierConfigurationResponseDto {

    private Long supplierId;

    private Map<String, Boolean> settings;

    private Integer maxDeliveryAttempts;

    private Integer maxShipmentsPerRoute;

    private Long substituteSupplierId;

    private String preferredLabelFormat;

    private String defaultShipmentSortOrder;

    public SupplierConfigurationResponseDto() {
    }

    public SupplierConfigurationResponseDto(final SupplierConfigurationDto configuration) {
        this.supplierId = configuration.supplierId().value();
        this.settings = new TreeMap<>();
        configuration.settings().forEach((setting, enabled) -> this.settings.put(setting.name(), enabled));
        this.maxDeliveryAttempts = configuration.maxDeliveryAttempts();
        this.maxShipmentsPerRoute = configuration.maxShipmentsPerRoute();
        this.substituteSupplierId = configuration.substituteSupplierId() == null
                ? null
                : configuration.substituteSupplierId().value();
        this.preferredLabelFormat = configuration.preferredLabelFormat();
        this.defaultShipmentSortOrder = configuration.defaultShipmentSortOrder();
    }
}
