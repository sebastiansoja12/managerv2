package com.warehouse.delivery.application.port.primary;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.*;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.Supplier;

public class DeliveryPortImpl implements DeliveryPort {

    private final DeliveryFactory deliveryFactory;

    private final DeliveryFinder deliveryFinder;

    private final DeliveryChangeService deliveryChangeService;

    public DeliveryPortImpl(final DeliveryFactory deliveryFactory,
                            final DeliveryFinder deliveryFinder,
                            final DeliveryChangeService deliveryChangeService) {
        this.deliveryFactory = deliveryFactory;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
    }

    @Override
    @Transactional
    public DeliverySnapshot createDelivery(final CreateDeliveryCommand command) {
        return create(command.target(), command.manual(), () -> this.deliveryFactory.create(command));
    }

    @Override
    @Transactional
    public DeliverySnapshot createReturnDelivery(final DeriveDeliveryCommand command) {
        return create(command.target(), command.manual(), () -> this.deliveryFactory.createReturn(
                this.deliveryFinder.getLatest(command.source()).snapshot(), command));
    }

    @Override
    @Transactional
    public DeliverySnapshot createFollowingDelivery(final DeriveDeliveryCommand command) {
        return create(command.target(), command.manual(), () -> this.deliveryFactory.createFollowing(
                this.deliveryFinder.getLatest(command.source()).snapshot(), command));
    }

    @Override
    @Transactional
    public DeliverySnapshot notifyCollected(final DeliveryId deliveryId, final DeliveryStepContext context) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyCollected(context), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot notifyAcceptedAtDepartment(final DeliveryId deliveryId, final DepartmentId departmentId,
                                                       final DeliveryStepContext context) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyAcceptedAtDepartment(departmentId, context), DeliveryAccepted::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot notifySentOut(final DeliveryId deliveryId, final DeliveryStepContext context) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifySentOut(context), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot notifyAttemptFailed(final DeliveryId deliveryId, final DeliveryAttemptResult result,
                                                final String comment, final DeliveryStepContext context) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyAttemptFailed(result, comment, context), DeliveryAttemptRecorded::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot notifyDelivered(final DeliveryId deliveryId, final SignatureId signatureId,
                                            final HandoverReceipt handoverReceipt, final DeliveryStepContext context) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyDelivered(signatureId, handoverReceipt, context), DeliveryCompleted::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot notifyCanceled(final DeliveryId deliveryId, final DeliveryCancelReason reason) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyCanceled(reason), DeliveryCanceled::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot assignCourier(final DeliveryId deliveryId, final DeliveryCarrier carrier) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.assignCourier(carrier), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot unassignCourier(final DeliveryId deliveryId) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.assignCourier(null), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot changePlan(final DeliveryId deliveryId, final DeliveryOrigin origin,
                                       final DeliveryDestination destination, final DeliveryConditions conditions) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.changePlan(origin, destination, conditions), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot changeDestinationDepartment(final DeliveryId deliveryId, final DepartmentId departmentId) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.changeDestinationDepartment(departmentId), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot correctAttemptResult(final DeliveryId deliveryId, final int stepNumber,
                                                 final DeliveryAttemptResult result) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.correctAttemptResult(stepNumber, result), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot changeStepComment(final DeliveryId deliveryId, final int stepNumber,
                                              final String comment) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.changeStepComment(stepNumber, comment), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot attachSignature(final DeliveryId deliveryId, final int stepNumber,
                                            final SignatureId signatureId) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.attachSignature(stepNumber, signatureId), DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot reassignStepCarrier(final DeliveryId deliveryId, final int stepNumber,
                                                final DeliveryCarrier carrier) {
        return this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.reassignStepCarrier(stepNumber, carrier), DeliveryModified::new);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliverySnapshot findDelivery(final DeliveryId deliveryId) {
        return this.deliveryFinder.get(deliveryId).snapshot();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target) {
        return this.deliveryFinder.findActive(target).map(Delivery::snapshot);
    }

    @Override
    @Transactional
    public void changeActiveDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                                  final Instant requestedAt) {
        this.deliveryFinder.findOpen(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                open -> open.changeDestinationDepartment(departmentId, requestedAt), DeliveryModified::new));
    }

    @Override
    @Transactional
    public void notifyActiveCollected(final DeliveryTarget target, final DeliveryStepContext context,
                                      final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyCollected(context, requestedAt), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void notifyActiveAcceptedAtDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                                 final DeliveryStepContext context, final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyAcceptedAtDepartment(departmentId, context, requestedAt), DeliveryAccepted::new);
    }

    @Override
    @Transactional
    public void notifyActiveSentOut(final DeliveryTarget target, final DeliveryStepContext context,
                                    final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifySentOut(context, requestedAt), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void notifyActiveDelivered(final DeliveryTarget target, final SignatureId signatureId,
                                      final HandoverReceipt handoverReceipt, final DeliveryStepContext context,
                                      final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyDelivered(signatureId, handoverReceipt, context, requestedAt), DeliveryCompleted::new);
    }

    @Override
    @Transactional
    public void notifyActiveCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                                     final Instant requestedAt) {
        this.deliveryFinder.findOpen(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                open -> open.notifyCanceled(reason, requestedAt), DeliveryCanceled::new));
    }

    @Override
    @Transactional
    public void changeActiveDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                                        final DepartmentId destinationDepartmentId, final Instant requestedAt) {
        this.deliveryFinder.findActive(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                active -> active.changeDepartments(originDepartmentId, destinationDepartmentId, requestedAt),
                DeliveryModified::new));
    }

    private DeliverySnapshot create(final DeliveryTarget target, final boolean manual,
                                    final Supplier<Delivery> newDelivery) {
        if (manual) {
            this.deliveryFinder.ensureNoCurrent(target);
            final Delivery delivery = newDelivery.get();
            this.deliveryFinder.findLatest(target).ifPresent(delivery::continueRequestsOf);
            return this.deliveryChangeService.save(delivery, DeliveryCreated::new);
        }
        return this.deliveryFinder.findLatest(target)
                .map(Delivery::snapshot)
                .orElseGet(() -> this.deliveryChangeService.save(newDelivery.get(), DeliveryCreated::new));
    }
}
