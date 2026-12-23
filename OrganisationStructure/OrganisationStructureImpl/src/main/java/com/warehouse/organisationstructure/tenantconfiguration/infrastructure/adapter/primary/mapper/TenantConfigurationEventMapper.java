package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper;

import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationDtoMapper;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public final class TenantConfigurationEventMapper {

    private TenantConfigurationEventMapper() {
    }

    public static TenantConfiguration toModel(final TenantConfigurationDto configuration) {
        return TenantConfigurationDtoMapper.toModelConfiguration(configuration);
    }
}
