package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentWorkflowConfigurationDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantConfigurationServiceAdapterTest {

    private final TenantConfigurationApiService tenantConfigurationApiService =
            mock(TenantConfigurationApiService.class);

    private final TenantConfigurationServiceAdapter adapter =
            new TenantConfigurationServiceAdapter(tenantConfigurationApiService);

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldReturnTenantSetting(final boolean allowed) {
        when(tenantConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(
                new ShipmentWorkflowConfigurationDto(null, null, false, false, false, 30, "16:00", allowed)));

        assertThat(adapter.allowsCollectingShipmentsOfAnotherCourier()).isEqualTo(allowed);
    }

    @Test
    void shouldForbidCollectingWhenTenantHasNoConfiguration() {
        assertThat(adapter.allowsCollectingShipmentsOfAnotherCourier()).isFalse();
    }

    @Test
    void shouldForbidCollectingWhenTenantHasNoWorkflowConfiguration() {
        when(tenantConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(null));

        assertThat(adapter.allowsCollectingShipmentsOfAnotherCourier()).isFalse();
    }

    private static ShipmentConfigurationDto configuration(final ShipmentWorkflowConfigurationDto workflow) {
        return new ShipmentConfigurationDto(null, null, null, workflow, null, null);
    }
}
