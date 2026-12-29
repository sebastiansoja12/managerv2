package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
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
        return switch (command.derivationType()) {
            case RETURN -> source.status() == DeliveryStatus.CLOSED
                    ? derive(command, departmentOrigin(source.destination().departmentId()),
                            courierDestination(source.origin().departmentId()))
                    : deriveFromLastKnownPlace(source, command, source.origin().departmentId());
            case REDIRECT -> deriveFromLastKnownPlace(source, command, source.destination().departmentId());
            case SPLIT -> derive(command, source.origin(), source.destination());
        };
    }

    public Delivery createAfterCanceledReturn(final Delivery returned, final Delivery returning,
                                              final UserId userId, final Instant requestedAt) {
        final DeliverySnapshot source = returned.snapshot();
        final Delivery delivery = createNextRun(source, userId,
                returned.state().requestTimes().withLifecycle(requestedAt));
        final DeliverySnapshot canceled = returning.snapshot();
        recordLastAcceptance(delivery, canceled.acceptedAt() == null ? source : canceled, userId);
        delivery.takeOverFromCourier(canceled);
        return delivery;
    }

    public Delivery createResumed(final Delivery consolidated, final DepartmentId departmentId, final UserId userId,
                                  final Instant requestedAt) {
        final DeliverySnapshot source = consolidated.snapshot();
        final Delivery delivery = createNextRun(source, userId,
                consolidated.state().requestTimes().withLifecycle(requestedAt));
        if (departmentId != null || source.acceptedAt() != null) {
            delivery.recordAcceptance(
                    Objects.requireNonNullElse(departmentId, source.currentDepartmentId()),
                    new DeliveryStepContext(userId, null, LocalDateTime.now(clock)));
        }
        return delivery;
    }

    private Delivery deriveFromLastKnownPlace(final DeliverySnapshot source, final DeriveDeliveryCommand command,
                                              final DepartmentId destinationDepartmentId) {
        final Delivery delivery = derive(command,
                source.acceptedAt() == null ? source.origin() : departmentOrigin(source.currentDepartmentId()),
                courierDestination(destinationDepartmentId));
        delivery.takeOverFromCourier(source);
        return delivery;
    }

    private void recordLastAcceptance(final Delivery delivery, final DeliverySnapshot previous,
                                      final UserId userId) {
        if (previous.acceptedAt() != null) {
            delivery.recordAcceptance(previous.currentDepartmentId(),
                    new DeliveryStepContext(userId, null, previous.acceptedAt()));
        }
    }

    private DeliveryOrigin departmentOrigin(final DepartmentId departmentId) {
        return new DeliveryOrigin(departmentId, PickupMethod.DEPARTMENT, null);
    }

    private DeliveryDestination courierDestination(final DepartmentId departmentId) {
        return new DeliveryDestination(departmentId, DeliveryMethod.COURIER, null);
    }

    private Delivery createNextRun(final DeliverySnapshot source, final UserId userId,
                                   final DeliveryRequestTimes requestTimes) {
        return create(new CreateDeliveryCommand(source.target(), source.origin(), source.destination(), null,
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
