package com.warehouse.delivery.application.port.primary;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import com.warehouse.delivery.domain.event.*;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class DeliveryPortImpl implements DeliveryPort {

    private final DeliveryFactory deliveryFactory;

    private final DeliveryFinder deliveryFinder;

    private final DeliveryChangeService deliveryChangeService;

    private final DeliveryRelationService deliveryRelationService;

    public DeliveryPortImpl(final DeliveryFactory deliveryFactory,
                            final DeliveryFinder deliveryFinder,
                            final DeliveryChangeService deliveryChangeService,
                            final DeliveryRelationService deliveryRelationService) {
        this.deliveryFactory = deliveryFactory;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
        this.deliveryRelationService = deliveryRelationService;
    }

    @Override
    @Transactional
    public DeliveryId createDelivery(final CreateDeliveryCommand command) {
        return findHandled(command.target(), command.manual())
                .orElseGet(() -> saveRequested(this.deliveryFactory.create(command), command.target()));
    }

    @Override
    @Transactional
    public DeliveryId createDerivedDelivery(final DeriveDeliveryCommand command) {
        return findHandled(command.target(), command.manual()).orElseGet(() -> derive(command));
    }

    @Override
    @Transactional
    public void notifyAttemptFailed(final DeliveryId deliveryId, final DeliveryAttemptResult result,
                                    final String comment, final DeliveryStepContext context) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyAttemptFailed(result, comment, context), DeliveryAttemptRecorded::new);
    }

    @Override
    @Transactional
    public void notifyCompletedManually(final DeliveryId deliveryId, final DeliveryStepContext context) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyCompletedManually(context, Instant.now()), DeliveryCompleted::new);
    }

    @Override
    @Transactional
    public void notifyCanceledManually(final DeliveryId deliveryId) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.notifyCanceledManually(Instant.now()), DeliveryCanceled::new);
    }

    @Override
    @Transactional
    public void assignCourier(final DeliveryId deliveryId, final DeliveryCarrier carrier) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.assignCourier(carrier), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void unassignCourier(final DeliveryId deliveryId) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.assignCourier(null), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void changePlan(final DeliveryId deliveryId, final DeliveryOrigin origin,
                           final DeliveryDestination destination, final DeliveryConditions conditions) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.changePlan(origin, destination, conditions), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void correctAttemptResult(final DeliveryId deliveryId, final DeliveryStepId stepId,
                                     final DeliveryAttemptResult result) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.correctAttemptResult(stepId, result), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void changeStepComment(final DeliveryId deliveryId, final DeliveryStepId stepId,
                                  final String comment) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.changeStepComment(stepId, comment), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void attachSignature(final DeliveryId deliveryId, final DeliveryStepId stepId,
                                final SignatureId signatureId) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.attachSignature(stepId, signatureId), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void reassignStepCarrier(final DeliveryId deliveryId, final DeliveryStepId stepId,
                                    final DeliveryCarrier carrier) {
        this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.reassignStepCarrier(stepId, carrier), DeliveryModified::new);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliverySnapshot findDelivery(final DeliveryId deliveryId) {
        return this.deliveryFinder.get(deliveryId).snapshot();
    }

    @Override
    @Transactional(readOnly = true)
    public DeliverySnapshot findLatestDelivery(final DeliveryTarget target) {
        return this.deliveryFinder.getLatest(target).snapshot();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeliverySnapshot> findLatestDeliveryIfPresent(final DeliveryTarget target) {
        return this.deliveryFinder.findLatest(target).map(Delivery::snapshot);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliverySnapshot> findDeliveries(final DepartmentId departmentId, final SupplierId supplierId,
                                                 final int offset, final int limit) {
        return this.deliveryFinder.find(departmentId, supplierId, offset, limit).stream()
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliverySnapshot> findCollectedDeliveries(final SupplierId supplierId, final int offset,
                                                          final int limit) {
        return this.deliveryFinder.findCollected(supplierId, offset, limit).stream()
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryRelation> findRelations(final DeliveryId deliveryId) {
        return this.deliveryRelationService.find(this.deliveryFinder.get(deliveryId).deliveryId());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target) {
        return this.deliveryFinder.findActive(target).map(Delivery::snapshot);
    }

    @Override
    @Transactional
    public void changeDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                            final Instant requestedAt) {
        this.deliveryFinder.findOpen(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                open -> open.changeDestinationDepartment(departmentId, requestedAt), DeliveryModified::new));
    }

    @Override
    @Transactional
    public void notifyCollected(final DeliveryTarget target, final DeliveryStepContext context,
                                final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyCollected(context, requestedAt), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void notifyAcceptedAtDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                           final DeliveryStepContext context, final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyAcceptedAtDepartment(departmentId, context, requestedAt),
                DeliveryAccepted::new);
    }

    @Override
    @Transactional
    public void notifySentOut(final DeliveryTarget target, final DeliveryStepContext context,
                              final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifySentOut(context, requestedAt), DeliveryModified::new);
    }

    @Override
    @Transactional
    public void notifyAttemptFailed(final DeliveryTarget target, final DeliveryAttemptResult result,
                                    final String comment, final DeliveryStepContext context,
                                    final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyAttemptFailed(result, comment, context, requestedAt),
                DeliveryAttemptRecorded::new);
    }

    @Override
    @Transactional
    public void notifyDelivered(final DeliveryTarget target, final SignatureId signatureId,
                                final HandoverReceipt handoverReceipt, final DeliveryStepContext context,
                                final Instant requestedAt) {
        this.deliveryChangeService.change(this.deliveryFinder.getLatest(target),
                delivery -> delivery.notifyDelivered(signatureId, handoverReceipt, context, requestedAt),
                DeliveryCompleted::new);
    }

    @Override
    @Transactional
    public void notifyCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                               final Instant requestedAt) {
        this.deliveryFinder.findOpen(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                open -> open.notifyCanceled(reason, requestedAt), DeliveryCanceled::new));
    }

    @Override
    @Transactional
    public void notifyReturnCanceled(final DeliveryTarget target, final UserId userId, final Instant requestedAt) {
        final Delivery latest = this.deliveryFinder.getLatest(target);
        if (latest.isOpen()) {
            latest.ensureRequestHandled(requestedAt);
        }
        if (latest.isReturned() && !latest.hasHandled(requestedAt)) {
            resumeReturned(latest, userId, requestedAt);
        }
    }

    @Override
    @Transactional
    public void changeDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                                  final DepartmentId destinationDepartmentId, final Instant requestedAt) {
        this.deliveryFinder.findActive(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                active -> active.changeDepartments(originDepartmentId, destinationDepartmentId, requestedAt),
                DeliveryModified::new));
    }

    private Optional<DeliveryId> findHandled(final DeliveryTarget target, final boolean manual) {
        if (manual) {
            this.deliveryFinder.ensureNoCurrent(target);
            return Optional.empty();
        }
        return this.deliveryFinder.findLatest(target).map(Delivery::deliveryId);
    }

    private DeliveryId derive(final DeriveDeliveryCommand command) {
        final Delivery source = this.deliveryFinder.getLatest(command.source());
        this.deliveryChangeService.change(source,
                delivery -> delivery.notifyDerived(command.derivationType()), DeliveryCanceled::new);
        final DeliveryId derivedId = saveRequested(
                this.deliveryFactory.createDerived(source.snapshot(), command), command.target());
        this.deliveryRelationService.link(source.deliveryId(), derivedId,
                DeliveryRelationType.valueOf(command.derivationType().name()));
        return derivedId;
    }

    private void resumeReturned(final Delivery returned, final UserId userId, final Instant requestedAt) {
        final Delivery returning = this.deliveryFinder.get(this.deliveryRelationService.getLaterDeliveryId(
                returned.deliveryId(), DeliveryRelationType.RETURN));
        final Delivery resumed = this.deliveryFactory.createAfterCanceledReturn(returned,
                this.deliveryFinder.getLatest(returning.target()), userId, requestedAt);
        save(resumed);
        this.deliveryRelationService.link(returned.deliveryId(), resumed.deliveryId(),
                DeliveryRelationType.CONTINUATION);
    }

    private DeliveryId saveRequested(final Delivery delivery, final DeliveryTarget target) {
        this.deliveryFinder.findLatest(target).ifPresent(delivery::continueRequestsOf);
        save(delivery);
        return delivery.deliveryId();
    }

    private void save(final Delivery delivery) {
        this.deliveryChangeService.save(delivery, DeliveryCreated::new);
    }
}
