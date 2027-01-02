package com.warehouse.delivery.application.port.primary;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.result.CourierIntakePage;
import com.warehouse.delivery.application.port.secondary.CourierIntakeRepository;
import com.warehouse.delivery.domain.vo.CourierIntake;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public class CourierIntakePortImpl implements CourierIntakePort {

    private final CourierIntakeRepository courierIntakeRepository;

    public CourierIntakePortImpl(final CourierIntakeRepository courierIntakeRepository) {
        this.courierIntakeRepository = courierIntakeRepository;
    }

    @Override
    @Transactional
    public void recordIntakes(final DeliverySnapshot delivery) {
        delivery.steps().stream()
                .filter(step -> step.status() == DeliveryStepStatus.ACCEPTED && step.carrier() != null)
                .map(step -> new CourierIntake(step.id(), delivery.target(), step.carrier(),
                        step.location().departmentId(), step.userId(), step.occurredAt()))
                .forEach(this.courierIntakeRepository::createOrUpdate);
    }

    @Override
    @Transactional(readOnly = true)
    public CourierIntakePage search(final SearchCourierIntakesCommand command) {
        return this.courierIntakeRepository.search(command);
    }
}
