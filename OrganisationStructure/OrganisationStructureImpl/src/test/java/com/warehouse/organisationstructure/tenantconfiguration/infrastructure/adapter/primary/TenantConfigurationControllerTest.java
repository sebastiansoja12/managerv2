package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLimitsDto;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantConfigurationControllerTest {

    @Mock
    private TenantConfigurationPort tenantConfigurationPort;

    @Test
    void shouldReturnCurrentTenantConfiguration() {
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.of(TenantTestFixtures.configuration()));
        final TenantConfigurationController controller =
                new TenantConfigurationController(tenantConfigurationPort);

        final ResponseEntity<TenantConfigurationDto> response = controller.getCurrent();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TenantTestFixtures.configurationDto(), response.getBody());
    }

    @Test
    void shouldReturnCurrentShipmentConfiguration() {
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.of(TenantTestFixtures.configuration()));
        final TenantConfigurationController controller =
                new TenantConfigurationController(tenantConfigurationPort);

        final ResponseEntity<ShipmentConfigurationDto> response = controller.getCurrentShipmentConfiguration();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TenantTestFixtures.shipmentConfigurationDto(), response.getBody());
    }

    @Test
    void shouldUpdateCurrentShipmentConfiguration() {
        when(tenantConfigurationPort.updateCurrentShipmentConfiguration(any(ShipmentConfiguration.class)))
                .thenReturn(TenantTestFixtures.configuration());
        final TenantConfigurationController controller =
                new TenantConfigurationController(tenantConfigurationPort);

        final ResponseEntity<ShipmentConfigurationDto> response =
                controller.updateCurrentShipmentConfiguration(TenantTestFixtures.shipmentConfigurationDto());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TenantTestFixtures.shipmentConfigurationDto(), response.getBody());
        final ArgumentCaptor<ShipmentConfiguration> shipmentConfigurationCaptor =
                ArgumentCaptor.forClass(ShipmentConfiguration.class);
        verify(tenantConfigurationPort).updateCurrentShipmentConfiguration(shipmentConfigurationCaptor.capture());
        assertEquals(31.5, shipmentConfigurationCaptor.getValue().getShipmentLimits().getMaxWeight());
        assertEquals("MGR", shipmentConfigurationCaptor.getValue().getTrackingNumberRule().getKey());
    }

    @Test
    void shouldReturnCurrentShipmentLimits() {
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.of(TenantTestFixtures.configuration()));
        final TenantConfigurationController controller =
                new TenantConfigurationController(tenantConfigurationPort);

        final ResponseEntity<ShipmentLimitsDto> response = controller.getCurrentShipmentLimits();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TenantTestFixtures.shipmentConfigurationDto().shipmentLimits(), response.getBody());
    }

    @Test
    void shouldReturnNotFoundWhenCurrentTenantHasNoConfiguration() {
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.empty());
        final TenantConfigurationController controller =
                new TenantConfigurationController(tenantConfigurationPort);

        final ResponseEntity<TenantConfigurationDto> response = controller.getCurrent();

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}
