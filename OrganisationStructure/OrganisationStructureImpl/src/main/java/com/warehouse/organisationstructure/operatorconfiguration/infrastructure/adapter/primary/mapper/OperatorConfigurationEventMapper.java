package com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper;

import com.warehouse.organisationstructure.api.dto.OperatorConfigurationDto;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper.OperatorConfigurationDtoMapper;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

public final class OperatorConfigurationEventMapper {

    private OperatorConfigurationEventMapper() {
    }

    public static OperatorConfiguration toModel(final OperatorConfigurationDto configuration) {
        return OperatorConfigurationDtoMapper.toModelConfiguration(configuration);
    }
}
