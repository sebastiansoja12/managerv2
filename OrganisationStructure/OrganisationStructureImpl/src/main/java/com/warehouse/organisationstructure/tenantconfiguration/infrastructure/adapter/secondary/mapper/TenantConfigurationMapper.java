package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;

public final class TenantConfigurationMapper {

    private TenantConfigurationMapper() {
    }

    public static TenantConfigurationEntity toEntity(final TenantId tenantId,
                                                       final TenantConfiguration configuration) {
        return TenantConfigurationEntity.fromModel(tenantId, configuration);
    }

    public static TenantConfiguration toModel(final TenantConfigurationEntity entity) {
        if (entity == null) {
            return null;
        }
        return entity.toModel();
    }
}
