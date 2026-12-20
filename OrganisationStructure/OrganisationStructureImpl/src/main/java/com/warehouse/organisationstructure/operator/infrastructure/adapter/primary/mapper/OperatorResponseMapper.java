package com.warehouse.organisationstructure.operator.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.api.dto.OperatorDto;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import com.warehouse.organisationstructure.api.dto.OperatorStatusDto;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper.OperatorConfigurationDtoMapper;

public final class OperatorResponseMapper {

    private OperatorResponseMapper() {
    }

    public static OperatorDto toDto(final OperatorView view) {
        if (view == null) {
            return null;
        }
        final OperatorSnapshot operator = view.operator();
        return new OperatorDto(
                operator.operatorId(),
                operator.registeringUserId(),
                operator.taxId(),
                operator.supportsLockers(),
                operator.supportsInternationalShipping(),
                operator.supportsCashOnDelivery(),
                operator.contactPhone(),
                operator.contactEmail(),
                operator.companyName(),
                operator.contractStartDate(),
                operator.contractEndDate(),
                operator.foundedDate(),
                OperatorConfigurationDtoMapper.toDtoConfiguration(view.configuration()),
                toDtoStatus(operator.status()),
                operator.createdAt(),
                operator.updatedAt()
        );
    }

    public static OperatorIdDto toDtoId(final OperatorId operatorId) {
        return new OperatorIdDto(operatorId.value());
    }

    private static OperatorStatusDto toDtoStatus(final OperatorStatus status) {
        return OperatorStatusDto.valueOf(status.name());
    }
}
