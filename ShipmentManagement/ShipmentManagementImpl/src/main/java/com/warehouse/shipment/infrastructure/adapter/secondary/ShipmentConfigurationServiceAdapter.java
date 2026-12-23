package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberPrefixModeDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.shipment.application.port.secondary.CurrentDepartmentCodePort;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.TenantShipmentConfigurationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentConfigurationServiceAdapter implements ShipmentConfigurationPort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentConfigurationServiceAdapter.class);

    private final TenantConfigurationApiService tenantConfigurationApiService;
    private final TenantShipmentConfigurationMapper mapper;
    private final CurrentDepartmentCodePort currentDepartmentCodePort;

    public ShipmentConfigurationServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService,
                                               final TenantShipmentConfigurationMapper mapper,
                                               final CurrentDepartmentCodePort currentDepartmentCodePort) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
        this.mapper = mapper;
        this.currentDepartmentCodePort = currentDepartmentCodePort;
    }

    @Override
    public TenantShipmentConfiguration getCurrentTenantShipmentConfiguration() {
        final ShipmentConfigurationDto shipmentConfiguration =
                tenantConfigurationApiService.getCurrentShipmentConfiguration();
        return mapper.map(shipmentConfiguration, currentDepartmentCode(shipmentConfiguration),
                tenantConfigurationApiService.getCurrentFeatures());
    }

    private DepartmentCode currentDepartmentCode(final ShipmentConfigurationDto configuration) {
        if (configuration == null
                || configuration.trackingNumberRule() == null
                || configuration.trackingNumberRule().prefixMode() != TrackingNumberPrefixModeDto.DEPARTMENT_CODE) {
            return null;
        }
        return currentDepartmentCodePort.currentDepartmentCode().orElse(null);
    }
}
