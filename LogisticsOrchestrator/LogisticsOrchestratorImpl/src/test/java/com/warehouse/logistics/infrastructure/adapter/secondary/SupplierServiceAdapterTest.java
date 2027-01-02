package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.supplier.api.dto.SupplierProfileDto;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SupplierServiceAdapterTest {

    private static final SupplierId COURIER = new SupplierId(4L);

    private static final SupplierCode COURIER_CODE = new SupplierCode("SUP-01");

    private static final VehicleId VEHICLE = new VehicleId(7L);

    private final SupplierConfigurationApiService supplierConfigurationApiService =
            mock(SupplierConfigurationApiService.class);

    private final SupplierApiService supplierApiService = mock(SupplierApiService.class);

    private final SupplierServiceAdapter adapter = new SupplierServiceAdapter(supplierApiService,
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

    @Test
    void shouldFindActiveCourierByCode() {
        when(supplierApiService.findProfileByCode(COURIER_CODE)).thenReturn(Optional.of(profile(true)));

        assertThat(adapter.findActiveSupplier(COURIER_CODE)).contains(new SupplierAssignment(COURIER, VEHICLE));
    }

    @Test
    void shouldNotFindInactiveCourierByCode() {
        when(supplierApiService.findProfileByCode(COURIER_CODE)).thenReturn(Optional.of(profile(false)));

        assertThat(adapter.findActiveSupplier(COURIER_CODE)).isEmpty();
    }

    private static SupplierProfileDto profile(final boolean active) {
        return new SupplierProfileDto(COURIER, COURIER_CODE, "Jan", "Kowalski", new DepartmentId(1L), null, active,
                VEHICLE);
    }

    private static SupplierConfigurationDto configuration(final Map<SupplierSetting, Boolean> settings) {
        return new SupplierConfigurationDto(COURIER, settings, null, null, null, null, null);
    }
}
