package com.warehouse.supplier.api.dto;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.SupplierId;

import java.util.Map;

public record SupplierConfigurationDto(
        SupplierId supplierId,
        Map<SupplierSetting, Boolean> settings,
        Integer maxDeliveryAttempts,
        Integer maxShipmentsPerRoute,
        SupplierId substituteSupplierId,
        String preferredLabelFormat,
        String defaultShipmentSortOrder) {

    public boolean isEnabled(final SupplierSetting setting) {
        return settings.getOrDefault(setting, setting.getDefaultValue());
    }
}
