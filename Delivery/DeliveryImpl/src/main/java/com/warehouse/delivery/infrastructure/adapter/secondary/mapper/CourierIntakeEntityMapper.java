package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.domain.vo.CourierIntake;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.CourierIntakeEntity;

public class CourierIntakeEntityMapper {

    private final DeliveryEmbeddableMapper embeddableMapper = new DeliveryEmbeddableMapper();

    public CourierIntakeEntity toEntity(final CourierIntake intake) {
        return new CourierIntakeEntity(intake.stepId(), this.embeddableMapper.toEmbeddable(intake.target()),
                this.embeddableMapper.toEmbeddable(intake.courier()), intake.departmentId(), intake.acceptedBy(),
                intake.broughtAt());
    }

    public CourierIntake toDomain(final CourierIntakeEntity entity) {
        return new CourierIntake(entity.getStepId(), this.embeddableMapper.toDomain(entity.getTarget()),
                this.embeddableMapper.toDomain(entity.getCourier()), entity.getDepartmentId(),
                entity.getAcceptedBy(), entity.getBroughtAt());
    }
}
