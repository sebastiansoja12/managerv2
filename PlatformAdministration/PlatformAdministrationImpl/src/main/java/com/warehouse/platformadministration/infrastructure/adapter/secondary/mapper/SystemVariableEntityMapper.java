package com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper;

import com.warehouse.platformadministration.domain.model.SystemVariable;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.PlatformSystemVariableEntity;

public final class SystemVariableEntityMapper {

    private SystemVariableEntityMapper() {
    }

    public static SystemVariable toModel(final PlatformSystemVariableEntity entity) {
        return new SystemVariable(entity.getKey(), entity.getValue(), entity.getUpdatedBy(), entity.getUpdatedAt());
    }

    public static PlatformSystemVariableEntity toEntity(final SystemVariable systemVariable) {
        return new PlatformSystemVariableEntity(systemVariable.key(), systemVariable.value(),
                systemVariable.updatedBy(), systemVariable.updatedAt());
    }
}
