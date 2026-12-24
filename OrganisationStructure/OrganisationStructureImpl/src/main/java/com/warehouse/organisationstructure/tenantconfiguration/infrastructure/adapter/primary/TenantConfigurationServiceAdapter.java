package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationsDto;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.DepartmentConfigurationOverrideApiMapper;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLimitsDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationDtoMapper;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;

import java.util.Optional;
import java.util.Set;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.FleetConfigurationDto;
import com.warehouse.organisationstructure.api.dto.CommunicationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.RegionalConfigurationDto;
import com.warehouse.organisationstructure.api.dto.SortingConfigurationDto;
import com.warehouse.organisationstructure.api.dto.PickupPointConfigurationDto;

public class TenantConfigurationServiceAdapter implements TenantConfigurationApiService {

    private final TenantConfigurationPort tenantConfigurationPort;

    private final DepartmentConfigurationOverrideApiMapper departmentConfigurationOverrideApiMapper =
            new DepartmentConfigurationOverrideApiMapper();

    public TenantConfigurationServiceAdapter(final TenantConfigurationPort tenantConfigurationPort) {
        this.tenantConfigurationPort = tenantConfigurationPort;
    }

    @Override
    public Optional<TenantConfigurationDto> getCurrent() {
        return tenantConfigurationPort.getCurrent()
                .map(TenantConfigurationDtoMapper::toDtoConfiguration);
    }

    @Override
    public Set<Feature> getCurrentFeatures() {
        return tenantConfigurationPort.getCurrent()
                .map(TenantConfiguration::getFeatures)
                .orElse(Set.of());
    }

    @Override
    public ShipmentConfigurationDto getCurrentShipmentConfiguration() {
        return tenantConfigurationPort.getCurrent()
                .map(configuration -> TenantConfigurationDtoMapper.toDtoShipmentConfiguration(
                        configuration.getShipmentConfiguration()))
                .orElse(null);
    }

    @Override
    public ShipmentConfigurationDto updateCurrentShipmentConfiguration(final ShipmentConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoShipmentConfiguration(tenantConfigurationPort
                .updateCurrentShipmentConfiguration(TenantConfigurationDtoMapper.toModelShipmentConfiguration(configuration))
                .getShipmentConfiguration());
    }

    @Override
    public ShipmentConfigurationDto updateCurrentPaymentsEnabled(final boolean paymentsEnabled) {
        return TenantConfigurationDtoMapper.toDtoShipmentConfiguration(
                tenantConfigurationPort.updateCurrentPaymentsEnabled(paymentsEnabled));
    }

    @Override
    public Optional<ShipmentLimitsDto> getCurrentShipmentLimits() {
        return tenantConfigurationPort.getCurrent()
                .map(TenantConfigurationDtoMapper::toDtoCurrentShipmentLimits);
    }

    @Override
    public ShipmentNotificationConfigurationDto getShipmentNotificationConfiguration(final TenantId tenantId) {
        return TenantConfigurationDtoMapper.mapShipmentNotificationConfiguration(
                tenantConfigurationPort.getShipmentNotificationConfiguration(tenantId));
    }

    @Override
    public DepartmentConfigurationDto getCurrentDepartmentConfiguration() {
        return TenantConfigurationDtoMapper.toDtoDepartmentConfiguration(tenantConfigurationPort.getCurrentDepartmentConfiguration());
    }

    @Override
    public DepartmentConfigurationDto updateCurrentDepartmentConfiguration(final DepartmentConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoDepartmentConfiguration(tenantConfigurationPort.updateCurrentDepartmentConfiguration(
                TenantConfigurationDtoMapper.toModelDepartmentConfiguration(configuration)));
    }

    @Override
    public DepartmentConfigurationDto getDepartmentConfiguration(final DepartmentId departmentId) {
        return TenantConfigurationDtoMapper.toDtoDepartmentConfiguration(tenantConfigurationPort.getDepartmentConfiguration(departmentId));
    }

    @Override
    public DepartmentConfigurationsDto getDepartmentConfigurations() {
        return departmentConfigurationOverrideApiMapper.toDto(tenantConfigurationPort.getDepartmentConfigurations());
    }

    @Override
    public FleetConfigurationDto getCurrentFleetConfiguration() {
        return TenantConfigurationDtoMapper.toDtoFleetConfiguration(tenantConfigurationPort.getCurrentFleetConfiguration());
    }

    @Override
    public FleetConfigurationDto updateCurrentFleetConfiguration(final FleetConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoFleetConfiguration(tenantConfigurationPort.updateCurrentFleetConfiguration(
                TenantConfigurationDtoMapper.toModelFleetConfiguration(configuration)));
    }

    @Override
    public CommunicationConfigurationDto getCurrentCommunicationConfiguration() {
        return TenantConfigurationDtoMapper.toDtoCommunicationConfiguration(tenantConfigurationPort.getCurrentCommunicationConfiguration());
    }

    @Override
    public CommunicationConfigurationDto updateCurrentCommunicationConfiguration(final CommunicationConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoCommunicationConfiguration(tenantConfigurationPort.updateCurrentCommunicationConfiguration(
                TenantConfigurationDtoMapper.toModelCommunicationConfiguration(configuration)));
    }

    @Override
    public RegionalConfigurationDto getCurrentRegionalConfiguration() {
        return TenantConfigurationDtoMapper.toDtoRegionalConfiguration(tenantConfigurationPort.getCurrentRegionalConfiguration());
    }

    @Override
    public RegionalConfigurationDto updateCurrentRegionalConfiguration(final RegionalConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoRegionalConfiguration(tenantConfigurationPort.updateCurrentRegionalConfiguration(
                TenantConfigurationDtoMapper.toModelRegionalConfiguration(configuration)));
    }

    @Override
    public SortingConfigurationDto getCurrentSortingConfiguration() {
        return TenantConfigurationDtoMapper.toDtoSortingConfiguration(tenantConfigurationPort.getCurrentSortingConfiguration());
    }

    @Override
    public SortingConfigurationDto updateCurrentSortingConfiguration(final SortingConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoSortingConfiguration(tenantConfigurationPort.updateCurrentSortingConfiguration(
                TenantConfigurationDtoMapper.toModelSortingConfiguration(configuration)));
    }

    @Override
    public PickupPointConfigurationDto getCurrentPickupPointConfiguration() {
        return TenantConfigurationDtoMapper.toDtoPickupPointConfiguration(tenantConfigurationPort.getCurrentPickupPointConfiguration());
    }

    @Override
    public PickupPointConfigurationDto updateCurrentPickupPointConfiguration(final PickupPointConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toDtoPickupPointConfiguration(tenantConfigurationPort.updateCurrentPickupPointConfiguration(
                TenantConfigurationDtoMapper.toModelPickupPointConfiguration(configuration)));
    }
}
