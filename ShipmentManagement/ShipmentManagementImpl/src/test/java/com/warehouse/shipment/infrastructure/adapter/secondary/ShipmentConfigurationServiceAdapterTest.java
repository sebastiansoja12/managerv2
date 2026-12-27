package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.*;
import com.warehouse.shipment.application.port.secondary.CurrentDepartmentCodePort;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.TenantShipmentConfigurationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShipmentConfigurationServiceAdapterTest {

    @Mock
    private TenantConfigurationApiService tenantConfigurationApiService;

    @Mock
    private CurrentDepartmentCodePort currentDepartmentCodePort;

    @Test
    void shouldGetCurrentTenantShipmentConfiguration() {
        when(tenantConfigurationApiService.getCurrentShipmentConfiguration())
                .thenReturn(new ShipmentConfigurationDto(
                        null,
                        null,
                        null,
                        new ShipmentWorkflowConfigurationDto(
                                DefaultShipmentStatusDto.PREPARED,
                                null,
                                false,
                                true,
                                false,
                                30,
                                "16:00",
                                false
                        ),
                        null,
                        null
                ));

        final ShipmentConfigurationServiceAdapter adapter = new ShipmentConfigurationServiceAdapter(
                tenantConfigurationApiService,
                new TenantShipmentConfigurationMapper(),
                currentDepartmentCodePort
        );

        final TenantShipmentConfiguration configuration = adapter.getCurrentTenantShipmentConfiguration();

        assertThat(configuration.workflowSettings().defaultStatus()).isEqualTo(ShipmentStatus.PREPARED);
    }

    @Test
    void shouldSupplyCurrentDepartmentCodeToDepartmentBasedTrackingRule() {
        when(tenantConfigurationApiService.getCurrentShipmentConfiguration())
                .thenReturn(new ShipmentConfigurationDto(
                        null,
                        null,
                        null,
                        null,
                        new TrackingNumberRuleDto(
                                TrackingNumberPrefixModeDto.DEPARTMENT_CODE,
                                "IGNORED",
                                "-",
                                TrackingNumberSourceDto.SEQUENCE,
                                8,
                                true,
                                TrackingNumberDateFormatDto.YYYYMMDD,
                                true
                        ),
                        null
                ));
        when(currentDepartmentCodePort.currentDepartmentCode()).thenReturn(Optional.of(new DepartmentCode("PO1")));
        final ShipmentConfigurationServiceAdapter adapter = new ShipmentConfigurationServiceAdapter(
                tenantConfigurationApiService,
                new TenantShipmentConfigurationMapper(),
                currentDepartmentCodePort
        );

        final TenantShipmentConfiguration configuration = adapter.getCurrentTenantShipmentConfiguration();

        assertThat(configuration.trackingNumberRule().key()).isEqualTo("PO1");
    }
}
