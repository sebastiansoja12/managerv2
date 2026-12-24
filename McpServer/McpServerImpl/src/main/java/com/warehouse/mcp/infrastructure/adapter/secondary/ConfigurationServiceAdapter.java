package com.warehouse.mcp.infrastructure.adapter.secondary;

import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.warehouse.mcp.application.port.secondary.ConfigurationServicePort;
import com.warehouse.mcp.domain.vo.ConfigurationSection;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.CommunicationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.FleetConfigurationDto;
import com.warehouse.organisationstructure.api.dto.PickupPointConfigurationDto;
import com.warehouse.organisationstructure.api.dto.RegionalConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.SortingConfigurationDto;

public class ConfigurationServiceAdapter implements ConfigurationServicePort {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final TenantConfigurationApiService tenantConfigurationApiService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public ConfigurationServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public Map<String, Object> find(final ConfigurationSection section) {
        final Object configuration = switch (section) {
            case SHIPMENT -> tenantConfigurationApiService.getCurrentShipmentConfiguration();
            case DEPARTMENTS -> tenantConfigurationApiService.getCurrentDepartmentConfiguration();
            case FLEET -> tenantConfigurationApiService.getCurrentFleetConfiguration();
            case COMMUNICATION -> tenantConfigurationApiService.getCurrentCommunicationConfiguration();
            case REGIONAL -> tenantConfigurationApiService.getCurrentRegionalConfiguration();
            case SORTING -> tenantConfigurationApiService.getCurrentSortingConfiguration();
            case PICKUP_POINTS -> tenantConfigurationApiService.getCurrentPickupPointConfiguration();
        };
        return toMap(configuration);
    }

    @Override
    public Map<String, Object> update(final ConfigurationSection section, final Map<String, Object> configuration) {
        final Object updated = switch (section) {
            case SHIPMENT -> tenantConfigurationApiService.updateCurrentShipmentConfiguration(
                    convert(configuration, ShipmentConfigurationDto.class));
            case DEPARTMENTS -> tenantConfigurationApiService.updateCurrentDepartmentConfiguration(
                    convert(configuration, DepartmentConfigurationDto.class));
            case FLEET -> tenantConfigurationApiService.updateCurrentFleetConfiguration(
                    convert(configuration, FleetConfigurationDto.class));
            case COMMUNICATION -> tenantConfigurationApiService.updateCurrentCommunicationConfiguration(
                    convert(configuration, CommunicationConfigurationDto.class));
            case REGIONAL -> tenantConfigurationApiService.updateCurrentRegionalConfiguration(
                    convert(configuration, RegionalConfigurationDto.class));
            case SORTING -> tenantConfigurationApiService.updateCurrentSortingConfiguration(
                    convert(configuration, SortingConfigurationDto.class));
            case PICKUP_POINTS -> tenantConfigurationApiService.updateCurrentPickupPointConfiguration(
                    convert(configuration, PickupPointConfigurationDto.class));
        };
        return toMap(updated);
    }

    private Map<String, Object> toMap(final Object configuration) {
        return configuration == null ? Map.of() : this.objectMapper.convertValue(configuration, MAP_TYPE);
    }

    private <T> T convert(final Map<String, Object> configuration, final Class<T> type) {
        try {
            return this.objectMapper.convertValue(configuration, type);
        } catch (final IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid configuration value: "
                    + exception.getMessage().lines().findFirst().orElse(""), exception);
        }
    }
}
