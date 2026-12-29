package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.delivery.domain.vo.DeliveryRequestTimes;
import java.time.Instant;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;

public class DeliveryFactory {

    private final Clock clock;

    public DeliveryFactory(final Clock clock) {
        this.clock = clock;
    }

    public Delivery create(final CreateDeliveryCommand command) {
        return create(command, DeliveryRequestTimes.startedAt(command.requestedAt()));
    }

    public Delivery createDerived(final DeliverySnapshot source, final DeriveDeliveryCommand command) {
        if (command.derivationType() != DeliveryDerivationType.RETURN) {
            return derive(command, source.origin(), source.destination());
        }
        return derive(command,
                new DeliveryOrigin(source.destination().departmentId(), PickupMethod.DEPARTMENT, null),
                new DeliveryDestination(source.origin().departmentId(), DeliveryMethod.COURIER, null));
    }

    public Delivery createRerouted(final Delivery rerouted, final DepartmentId destinationDepartmentId,
                                   final UserId userId) {
        final DeliverySnapshot source = rerouted.snapshot();
        final Delivery delivery = createNextRun(source, source.destination().withDepartment(destinationDepartmentId),
                userId, rerouted.state().requestTimes());
        if (source.acceptedAt() != null) {
            delivery.recordAcceptance(source.currentDepartmentId(),
                    new DeliveryStepContext(userId, null, source.acceptedAt()));
        }
        delivery.takeOverFromCourier(source);
        return delivery;
    }

    public Delivery createResumed(final Delivery consolidated, final DepartmentId departmentId, final UserId userId,
                                  final Instant requestedAt) {
        final DeliverySnapshot source = consolidated.snapshot();
        final Delivery delivery = createNextRun(source, source.destination(), userId,
                consolidated.state().requestTimes().withLifecycle(requestedAt));
        if (departmentId != null || source.acceptedAt() != null) {
            delivery.recordAcceptance(
                    Objects.requireNonNullElse(departmentId, source.currentDepartmentId()),
                    new DeliveryStepContext(userId, null, LocalDateTime.now(clock)));
        }
        return delivery;
    }

    private Delivery createNextRun(final DeliverySnapshot source, final DeliveryDestination destination,
                                   final UserId userId, final DeliveryRequestTimes requestTimes) {
        return create(new CreateDeliveryCommand(source.target(), source.origin(), destination, null,
                source.conditions(), userId, requestTimes.lifecycleRequestedAt()), requestTimes);
    }

    private Delivery create(final CreateDeliveryCommand command, final DeliveryRequestTimes requestTimes) {
        return new Delivery(DeliveryId.generate(), command, requestTimes, LocalDateTime.now(clock));
    }

    private Delivery derive(final DeriveDeliveryCommand command, final DeliveryOrigin origin,
                            final DeliveryDestination destination) {
        return create(new CreateDeliveryCommand(command.target(), origin,
                command.destinationDepartmentId() == null ? destination
                        : destination.withDepartment(command.destinationDepartmentId()),
                null, new DeliveryConditions(command.signatureRequired(), null, null), command.userId(),
                command.requestedAt()));
    }
}
