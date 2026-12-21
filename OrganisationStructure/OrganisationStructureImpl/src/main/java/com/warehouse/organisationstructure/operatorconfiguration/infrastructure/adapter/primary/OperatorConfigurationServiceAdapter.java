package com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationsDto;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper.DepartmentConfigurationOverrideApiMapper;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.OperatorConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLimitsDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper.OperatorConfigurationDtoMapper;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.primary.OperatorConfigurationPort;

import java.util.Optional;
import java.util.Set;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.FleetConfigurationDto;
import com.warehouse.organisationstructure.api.dto.CommunicationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.RegionalConfigurationDto;
import com.warehouse.organisationstructure.api.dto.SortingConfigurationDto;
import com.warehouse.organisationstructure.api.dto.PickupPointConfigurationDto;

public class OperatorConfigurationServiceAdapter implements OperatorConfigurationApiService {

    private final OperatorConfigurationPort operatorConfigurationPort;

    private final DepartmentConfigurationOverrideApiMapper departmentConfigurationOverrideApiMapper =
            new DepartmentConfigurationOverrideApiMapper();

    public OperatorConfigurationServiceAdapter(final OperatorConfigurationPort operatorConfigurationPort) {
        this.operatorConfigurationPort = operatorConfigurationPort;
    }

    @Override
    public Optional<OperatorConfigurationDto> getCurrent() {
        return operatorConfigurationPort.getCurrent()
                .map(OperatorConfigurationDtoMapper::toDtoConfiguration);
    }

    @Override
    public Set<Feature> getCurrentFeatures() {
        return operatorConfigurationPort.getCurrent()
                .map(OperatorConfiguration::getFeatures)
                .orElse(Set.of());
    }

    @Override
    public ShipmentConfigurationDto getCurrentShipmentConfiguration() {
        return operatorConfigurationPort.getCurrent()
                .map(configuration -> OperatorConfigurationDtoMapper.toDtoShipmentConfiguration(
                        configuration.getShipmentConfiguration()))
                .orElse(null);
    }

    @Override
    public ShipmentConfigurationDto updateCurrentShipmentConfiguration(final ShipmentConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoShipmentConfiguration(operatorConfigurationPort
                .updateCurrentShipmentConfiguration(OperatorConfigurationDtoMapper.toModelShipmentConfiguration(configuration))
                .getShipmentConfiguration());
    }

    @Override
    public ShipmentConfigurationDto updateCurrentPaymentsEnabled(final boolean paymentsEnabled) {
        return OperatorConfigurationDtoMapper.toDtoShipmentConfiguration(
                operatorConfigurationPort.updateCurrentPaymentsEnabled(paymentsEnabled));
    }

    @Override
    public Optional<ShipmentLimitsDto> getCurrentShipmentLimits() {
        return operatorConfigurationPort.getCurrent()
                .map(OperatorConfigurationDtoMapper::toDtoCurrentShipmentLimits);
    }

    @Override
    public ShipmentNotificationConfigurationDto getShipmentNotificationConfiguration(final OperatorId operatorId) {
        return OperatorConfigurationDtoMapper.mapShipmentNotificationConfiguration(
                operatorConfigurationPort.getShipmentNotificationConfiguration(operatorId));
    }

    @Override
    public DepartmentConfigurationDto getCurrentDepartmentConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoDepartmentConfiguration(operatorConfigurationPort.getCurrentDepartmentConfiguration());
    }

    @Override
    public DepartmentConfigurationDto updateCurrentDepartmentConfiguration(final DepartmentConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoDepartmentConfiguration(operatorConfigurationPort.updateCurrentDepartmentConfiguration(
                OperatorConfigurationDtoMapper.toModelDepartmentConfiguration(configuration)));
    }

    @Override
    public DepartmentConfigurationDto getDepartmentConfiguration(final DepartmentId departmentId) {
        return OperatorConfigurationDtoMapper.toDtoDepartmentConfiguration(operatorConfigurationPort.getDepartmentConfiguration(departmentId));
    }

    @Override
    public DepartmentConfigurationsDto getDepartmentConfigurations() {
        return departmentConfigurationOverrideApiMapper.toDto(operatorConfigurationPort.getDepartmentConfigurations());
    }

    @Override
    public FleetConfigurationDto getCurrentFleetConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoFleetConfiguration(operatorConfigurationPort.getCurrentFleetConfiguration());
    }

    @Override
    public FleetConfigurationDto updateCurrentFleetConfiguration(final FleetConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoFleetConfiguration(operatorConfigurationPort.updateCurrentFleetConfiguration(
                OperatorConfigurationDtoMapper.toModelFleetConfiguration(configuration)));
    }

    @Override
    public CommunicationConfigurationDto getCurrentCommunicationConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoCommunicationConfiguration(operatorConfigurationPort.getCurrentCommunicationConfiguration());
    }

    @Override
    public CommunicationConfigurationDto updateCurrentCommunicationConfiguration(final CommunicationConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoCommunicationConfiguration(operatorConfigurationPort.updateCurrentCommunicationConfiguration(
                OperatorConfigurationDtoMapper.toModelCommunicationConfiguration(configuration)));
    }

    @Override
    public RegionalConfigurationDto getCurrentRegionalConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoRegionalConfiguration(operatorConfigurationPort.getCurrentRegionalConfiguration());
    }

    @Override
    public RegionalConfigurationDto updateCurrentRegionalConfiguration(final RegionalConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoRegionalConfiguration(operatorConfigurationPort.updateCurrentRegionalConfiguration(
                OperatorConfigurationDtoMapper.toModelRegionalConfiguration(configuration)));
    }

    @Override
    public SortingConfigurationDto getCurrentSortingConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoSortingConfiguration(operatorConfigurationPort.getCurrentSortingConfiguration());
    }

    @Override
    public SortingConfigurationDto updateCurrentSortingConfiguration(final SortingConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoSortingConfiguration(operatorConfigurationPort.updateCurrentSortingConfiguration(
                OperatorConfigurationDtoMapper.toModelSortingConfiguration(configuration)));
    }

    @Override
    public PickupPointConfigurationDto getCurrentPickupPointConfiguration() {
        return OperatorConfigurationDtoMapper.toDtoPickupPointConfiguration(operatorConfigurationPort.getCurrentPickupPointConfiguration());
    }

    @Override
    public PickupPointConfigurationDto updateCurrentPickupPointConfiguration(final PickupPointConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toDtoPickupPointConfiguration(operatorConfigurationPort.updateCurrentPickupPointConfiguration(
                OperatorConfigurationDtoMapper.toModelPickupPointConfiguration(configuration)));
    }
}
