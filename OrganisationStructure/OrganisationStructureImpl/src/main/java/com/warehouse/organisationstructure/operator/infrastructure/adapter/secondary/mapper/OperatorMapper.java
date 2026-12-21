package com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.mapper;

import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorState;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.entity.OperatorEntity;

public final class OperatorMapper {

    private OperatorMapper() {
    }

    public static Operator toModel(final OperatorEntity entity) {
        if (entity == null) {
            return null;
        }
        return Operator.rehydrate(new OperatorState(
                entity.getOperatorId(),
                entity.getRegisteringUserId(),
                new OperatorDetails(
                        entity.getTaxId(),
                        entity.isSupportsLockers(),
                        entity.isSupportsInternationalShipping(),
                        entity.isSupportsCashOnDelivery(),
                        entity.getContactPhone(),
                        entity.getContactEmail(),
                        entity.getCompanyName(),
                        entity.getContractStartDate(),
                        entity.getContractEndDate(),
                        entity.getFoundedDate()
                ),
                null,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        ));
    }

    public static OperatorEntity toEntity(final Operator operator) {
        return new OperatorEntity(
                operator.getOperatorId(),
                operator.getRegisteringUserId(),
                operator.getTaxId(),
                operator.isSupportsLockers(),
                operator.isSupportsInternationalShipping(),
                operator.isSupportsCashOnDelivery(),
                operator.getContactPhone(),
                operator.getContactEmail(),
                operator.getCompanyName(),
                operator.getContractStartDate(),
                operator.getContractEndDate(),
                operator.getFoundedDate(),
                operator.getStatus(),
                operator.getCreatedAt(),
                operator.getUpdatedAt()
        );
    }
}
