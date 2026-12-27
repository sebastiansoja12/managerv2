package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SupplierServiceAdapterTest {

    private static final SupplierId COURIER = new SupplierId(4L);

    private final SupplierConfigurationApiService supplierConfigurationApiService =
            mock(SupplierConfigurationApiService.class);

    private final SupplierServiceAdapter adapter = new SupplierServiceAdapter(mock(SupplierApiService.class),
            supplierConfigurationApiService, Optional::empty);

    @Test
    void shouldAllowCollectingWhenSettingIsEnabled() {
        when(supplierConfigurationApiService.findBySupplierId(COURIER)).thenReturn(Optional.of(
                configuration(Map.of(SupplierSetting.ALLOW_COLLECTION_BY_ANOTHER_COURIER, true))));

        assertThat(adapter.allowsCollectionByAnotherCourier(COURIER)).isTrue();
    }

    @Test
    void shouldForbidCollectingByDefault() {
        when(supplierConfigurationApiService.findBySupplierId(COURIER))
                .thenReturn(Optional.of(configuration(Map.of())));

        assertThat(adapter.allowsCollectionByAnotherCourier(COURIER)).isFalse();
    }

    @Test
    void shouldForbidCollectingWhenCourierHasNoConfiguration() {
        when(supplierConfigurationApiService.findBySupplierId(COURIER)).thenReturn(Optional.empty());

        assertThat(adapter.allowsCollectionByAnotherCourier(COURIER)).isFalse();
    }

    private static SupplierConfigurationDto configuration(final Map<SupplierSetting, Boolean> settings) {
        return new SupplierConfigurationDto(COURIER, settings, null, null, null, null, null);
    }
}
