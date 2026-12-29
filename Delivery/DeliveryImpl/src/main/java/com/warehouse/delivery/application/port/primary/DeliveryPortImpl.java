package com.warehouse.delivery.application.port.primary;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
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
    public DeliverySnapshot createDelivery(final CreateDeliveryCommand command) {
        return findHandled(command.target(), command.manual())
                .orElseGet(() -> saveRequested(this.deliveryFactory.create(command), command.target()));
    }

    @Override
    @Transactional
    public DeliverySnapshot createDerivedDelivery(final DeriveDeliveryCommand command) {
        return findHandled(command.target(), command.manual()).orElseGet(() -> derive(command));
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
    public List<DeliveryRelation> findRelations(final DeliveryId deliveryId) {
        return this.deliveryRelationService.find(this.deliveryFinder.get(deliveryId).snapshot().deliveryId());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target) {
        return this.deliveryFinder.findActive(target).map(Delivery::snapshot);
    }

    @Override
    @Transactional
    public void changeDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                            final UserId userId, final Instant requestedAt) {
        this.deliveryFinder.findOpen(target).ifPresent(delivery -> {
            if (delivery.isConsolidated()) {
                this.deliveryChangeService.change(delivery, consolidated ->
                        consolidated.changeDestinationDepartment(departmentId, requestedAt), DeliveryModified::new);
            } else {
                reroute(delivery, departmentId, userId, requestedAt);
            }
        });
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
    public void changeDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                                  final DepartmentId destinationDepartmentId, final Instant requestedAt) {
        this.deliveryFinder.findActive(target).ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                active -> active.changeDepartments(originDepartmentId, destinationDepartmentId, requestedAt),
                DeliveryModified::new));
    }

    private Optional<DeliverySnapshot> findHandled(final DeliveryTarget target, final boolean manual) {
        if (manual) {
            this.deliveryFinder.ensureNoCurrent(target);
            return Optional.empty();
        }
        return this.deliveryFinder.findLatest(target).map(Delivery::snapshot);
    }

    private DeliverySnapshot derive(final DeriveDeliveryCommand command) {
        final Delivery source = this.deliveryFinder.getLatest(command.source());
        final DeliverySnapshot earlier = this.deliveryChangeService.change(source,
                delivery -> delivery.notifyDerived(command.derivationType()), DeliveryCanceled::new);
        final DeliverySnapshot derived = saveRequested(this.deliveryFactory.createDerived(earlier, command),
                command.target());
        this.deliveryRelationService.link(earlier.deliveryId(), derived.deliveryId(),
                DeliveryRelationType.valueOf(command.derivationType().name()));
        return derived;
    }

    private void reroute(final Delivery delivery, final DepartmentId departmentId, final UserId userId,
                         final Instant requestedAt) {
        final DeliverySnapshot earlier = this.deliveryChangeService.change(delivery,
                active -> active.notifyRerouted(departmentId, requestedAt), DeliveryCanceled::new);
        if (delivery.isRerouted()) {
            final DeliverySnapshot later =
                    save(this.deliveryFactory.createRerouted(delivery, departmentId, userId));
            this.deliveryRelationService.link(earlier.deliveryId(), later.deliveryId(),
                    DeliveryRelationType.REROUTE);
        }
    }

    private DeliverySnapshot saveRequested(final Delivery delivery, final DeliveryTarget target) {
        this.deliveryFinder.findLatest(target).ifPresent(delivery::continueRequestsOf);
        return save(delivery);
    }

    private DeliverySnapshot save(final Delivery delivery) {
        return this.deliveryChangeService.save(delivery, DeliveryCreated::new);
    }
}
