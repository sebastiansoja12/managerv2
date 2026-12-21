package com.warehouse.supplier.api.dto;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.SupplierId;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SupplierConfigurationDtoTest {

    @Test
    void shouldReturnStoredValueWhenSettingIsPresent() {
        final SupplierConfigurationDto configuration = configuration(Map.of(SupplierSetting.REQUIRE_PICKUP_SCAN, false));

        assertThat(configuration.isEnabled(SupplierSetting.REQUIRE_PICKUP_SCAN)).isFalse();
    }

    @Test
    void shouldReturnDefaultValueWhenSettingIsMissing() {
        final SupplierConfigurationDto configuration = configuration(Map.of());

        assertThat(configuration.isEnabled(SupplierSetting.REQUIRE_PICKUP_SCAN)).isTrue();
        assertThat(configuration.isEnabled(SupplierSetting.ALLOW_SHIPMENT_TRANSFER)).isFalse();
    }

    private SupplierConfigurationDto configuration(final Map<SupplierSetting, Boolean> settings) {
        return new SupplierConfigurationDto(new SupplierId(1L), settings, 3, null, null, "PDF_A6", "DELIVERY_ORDER");
    }
}
