package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;

import java.util.Map;
import java.util.Optional;

public class TenantShipmentSettingsServiceAdapter implements TenantShipmentSettingsServicePort {

    private static final TypeReference<Map<String, Object>> SETTINGS_TYPE = new TypeReference<>() {
    };

    private final TenantConfigurationApiService tenantConfigurationApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    private final ObjectMapper objectMapper;

    public TenantShipmentSettingsServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService,
                                                  final TenantScopeExecutor tenantScopeExecutor,
                                                  final ObjectMapper objectMapper) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<TenantShipmentSettings> find(final TenantScope tenantScope) {
        final ShipmentConfigurationDto configuration = tenantScopeExecutor.execute(tenantScope,
                tenantConfigurationApiService::getCurrentShipmentConfiguration);
        return Optional.ofNullable(configuration).map(this::toSettings);
    }

    @Override
    public TenantShipmentSettings update(final TenantScope tenantScope, final TenantShipmentSettings settings) {
        final ShipmentConfigurationDto configuration = objectMapper.convertValue(settings.values(),
                ShipmentConfigurationDto.class);
        return toSettings(tenantScopeExecutor.execute(tenantScope,
                () -> tenantConfigurationApiService.updateCurrentShipmentConfiguration(configuration)));
    }

    @Override
    public TenantShipmentSettings updatePaymentsEnabled(final TenantScope tenantScope,
                                                          final boolean paymentsEnabled) {
        return toSettings(tenantScopeExecutor.execute(tenantScope,
                () -> tenantConfigurationApiService.updateCurrentPaymentsEnabled(paymentsEnabled)));
    }

    private TenantShipmentSettings toSettings(final ShipmentConfigurationDto configuration) {
        return new TenantShipmentSettings(objectMapper.convertValue(configuration, SETTINGS_TYPE));
    }
}
