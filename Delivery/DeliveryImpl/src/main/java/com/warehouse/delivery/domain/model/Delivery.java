package com.warehouse.delivery.domain.model;

import com.warehouse.delivery.domain.vo.DeliveryRequestTimes;
import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.*;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryStepNotFoundException;
import com.warehouse.delivery.domain.vo.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Delivery {

    private final DeliveryId deliveryId;
    private final DeliveryTarget target;
    private final LocalDateTime createdAt;
    private final List<DeliveryStep> steps;
    private DeliveryStatus status;
    private DeliveryCancelReason cancelReason;
    private DeliveryOrigin origin;
    private DeliveryDestination destination;
    private DeliveryCarrier carrier;
    private DeliveryCollection collectedBy;
    private DeliveryConditions conditions;
    private LocalDateTime closedAt;
    private DeliveryRequestTimes requestTimes;
    private Long version;

    private Delivery(final DeliveryState state) {
        final DeliverySnapshot snapshot = state.snapshot();
        this.deliveryId = snapshot.deliveryId();
        this.target = snapshot.target();
        this.createdAt = snapshot.createdAt();
        this.steps = new ArrayList<>(snapshot.steps().stream().map(DeliveryStep::rehydrate).toList());
        this.status = snapshot.status();
        this.cancelReason = snapshot.cancelReason();
        this.origin = snapshot.origin();
        this.destination = snapshot.destination();
        this.carrier = snapshot.carrier();
        this.collectedBy = snapshot.collectedBy();
        this.conditions = snapshot.conditions();
        this.closedAt = snapshot.closedAt();
        this.requestTimes = state.requestTimes();
        this.version = state.version();
    }

    Delivery(final DeliveryId deliveryId, final CreateDeliveryCommand command,
             final DeliveryRequestTimes requestTimes, final LocalDateTime createdAt) {
        this.deliveryId = deliveryId;
        this.target = command.target();
        this.createdAt = createdAt;
        this.status = DeliveryStatus.CREATED;
        this.origin = command.origin();
        this.destination = command.destination();
        this.carrier = command.carrier();
        this.conditions = command.conditions();
        this.requestTimes = requestTimes;
        this.steps = new ArrayList<>();
        this.steps.add(DeliveryStep.of(1, DeliveryStepStatus.CREATED, command.origin().location(),
                new DeliveryStepContext(command.userId(), null, createdAt)));
    }

    public static Delivery rehydrate(final DeliveryState state) {
        return new Delivery(state);
    }

    public DeliveryId deliveryId() {
        return deliveryId;
    }

    public DeliveryTarget target() {
        return target;
    }

    public void notifyCollected(final DeliveryStepContext context, final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        ensureActive();
        final DeliveryCarrier collector = context.carrier();
        ensureCourier(collector);
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
        if (lastStepIs(DeliveryStepStatus.COLLECTED) && this.collectedBy.isHeldBy(collector)) {
            return;
        }
        if (this.carrier == null || this.carrier.supplierId().equals(collector.supplierId())) {
            this.carrier = collector;
        }
        this.collectedBy = DeliveryCollection.startedBy(collector, context.occurredAt());
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.COLLECTED,
                locatedAt(DeliveryLocationType.COURIER), withAssignedCarrier(context)));
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    public void notifyAcceptedAtDepartment(final DepartmentId departmentId, final DeliveryStepContext context,
                                           final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        ensureActive();
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
        if (lastStepIs(DeliveryStepStatus.ACCEPTED) && Objects.equals(currentDepartmentId(), departmentId)) {
            return;
        }
        recordAcceptance(departmentId, context);
    }

    void takeOverFromCourier(final DeliverySnapshot previous) {
        previous.steps().reversed().stream()
                .filter(step -> step.status() == DeliveryStepStatus.ACCEPTED
                        || step.status() == DeliveryStepStatus.COLLECTED
                        || step.status() == DeliveryStepStatus.OUT_FOR_DELIVERY)
                .findFirst()
                .filter(step -> step.status() != DeliveryStepStatus.ACCEPTED)
                .ifPresent(step -> {
                    this.carrier = previous.carrier();
                    this.collectedBy = previous.collectedBy();
                    addStep(DeliveryStep.of(nextStepNumber(), step.status(), step.location(),
                            new DeliveryStepContext(step.userId(), step.carrier(), step.occurredAt())));
                    this.status = DeliveryStatus.IN_PROGRESS;
                });
    }

    void recordAcceptance(final DepartmentId departmentId, final DeliveryStepContext context) {
        releaseCollection(context);
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.ACCEPTED,
                DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId), withAssignedCarrier(context)));
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    public void notifySentOut(final DeliveryStepContext context, final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        ensureActive();
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
        if (lastStepIs(DeliveryStepStatus.OUT_FOR_DELIVERY)) {
            return;
        }
        ensureCourier(this.carrier);
        releaseCollection(context);
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.OUT_FOR_DELIVERY,
                locatedAt(DeliveryLocationType.COURIER), withAssignedCarrier(context)));
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    public void notifyAttemptFailed(final DeliveryAttemptResult result, final String comment,
                                    final DeliveryStepContext context) {
        ensureActive();
        addStep(DeliveryStep.failedAttempt(nextStepNumber(), locatedAt(DeliveryLocationType.RECIPIENT), result, comment,
                withAssignedCarrier(context)));
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    public void notifyAttemptFailed(final DeliveryAttemptResult result, final String comment,
                                    final DeliveryStepContext context, final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        if (isReturned()) {
            addStep(DeliveryStep.failedAttempt(nextStepNumber(), locatedAt(DeliveryLocationType.RECIPIENT), result,
                    comment, withAssignedCarrier(context)));
        } else {
            notifyAttemptFailed(result, comment, context);
        }
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
    }

    public void notifyDelivered(final SignatureId signatureId, final HandoverReceipt handoverReceipt,
                                final DeliveryStepContext context, final Instant requestedAt) {
        if (this.status == DeliveryStatus.CLOSED || hasHandled(requestedAt)) {
            return;
        }
        close(this.destination.location(), signatureId, handoverReceipt, context);
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
    }

    public void notifyCompletedManually(final DeliveryStepContext context, final Instant requestedAt) {
        close(this.destination.location(), null, null, context);
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
    }

    public void notifyDeliveredToDepartment(final DepartmentId departmentId, final DeliveryStepContext context,
                                            final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        notifyAcceptedAtDepartment(departmentId, context, requestedAt);
        close(DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId), null, null, context);
    }

    public void notifyCanceled(final DeliveryCancelReason reason, final Instant requestedAt) {
        if (requestedAt.equals(this.requestTimes.lifecycleRequestedAt())) {
            return;
        }
        this.requestTimes = this.requestTimes.withLifecycle(requestedAt);
        if (this.status == DeliveryStatus.CANCELED && !isConsolidated()) {
            return;
        }
        if (this.status == DeliveryStatus.CLOSED) {
            throw new DeliveryModificationException(DeliveryFailure.CLOSED.message());
        }
        if (reason == null) {
            throw new DeliveryModificationException(DeliveryFailure.CANCEL_REASON_REQUIRED.message());
        }
        cancel(reason);
    }

    public void notifyCanceledManually(final Instant requestedAt) {
        if (this.status != DeliveryStatus.CANCELED) {
            notifyCanceled(DeliveryCancelReason.MANUAL, requestedAt);
        }
    }

    public void notifyDerived(final DeliveryDerivationType derivationType) {
        if (!isOpen()) {
            return;
        }
        switch (derivationType) {
            case RETURN -> cancel(DeliveryCancelReason.RETURNED);
            case REDIRECT -> cancel(DeliveryCancelReason.REDIRECTED);
            case SPLIT -> { }
        }
    }

    public void notifyConsolidated(final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        notifyCanceled(DeliveryCancelReason.CONSOLIDATED, requestedAt);
    }

    public void notifyConsolidationStarted(final DeliveryOrigin newOrigin, final DeliveryDestination newDestination,
                                           final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        ensureActive();
        this.requestTimes = DeliveryRequestTimes.startedAt(requestedAt);
        this.origin = newOrigin;
        this.destination = newDestination;
    }

    public void notifyConsolidationCanceled(final DeliveryCancelReason reason, final Instant requestedAt) {
        if (hasHandled(requestedAt)) {
            return;
        }
        notifyCanceled(reason, requestedAt);
    }

    public void continueRequestsOf(final Delivery previous) {
        this.requestTimes = previous.requestTimes;
    }

    public boolean hasHandled(final Instant requestedAt) {
        return !this.requestTimes.isNewLifecycle(requestedAt);
    }

    public void ensureRequestHandled(final Instant requestedAt) {
        if (!hasHandled(requestedAt)) {
            throw new DeliveryModificationException(DeliveryFailure.PRECEDING_REQUEST_MISSING.message());
        }
    }

    public void assignCourier(final DeliveryCarrier newCarrier) {
        ensureActive();
        this.carrier = newCarrier;
    }

    public void assignAwaitingCourier(final DeliveryCarrier newCarrier) {
        if (!isAwaitingCourierAtDestination()) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_AWAITING_COURIER.message());
        }
        this.carrier = newCarrier;
    }

    public void transferToCourier(final SupplierId currentSupplierId, final DeliveryCarrier nextCarrier) {
        if (!isActive() || !isAssignedTo(currentSupplierId)) {
            return;
        }
        this.carrier = nextCarrier;
    }

    public void changePlan(final DeliveryOrigin newOrigin, final DeliveryDestination newDestination,
                           final DeliveryConditions newConditions) {
        ensureActive();
        if (!this.origin.equals(newOrigin) || !this.destination.equals(newDestination)) {
            ensureNotPickedUp();
        }
        this.origin = newOrigin;
        this.destination = newDestination;
        this.conditions = newConditions;
    }

    public void changeDestinationDepartment(final DepartmentId departmentId, final Instant requestedAt) {
        if (!this.requestTimes.isNewRoute(requestedAt)) {
            return;
        }
        this.requestTimes = this.requestTimes.withRoute(requestedAt);
        if (departmentId == null || this.destination.method() != DeliveryMethod.COURIER) {
            return;
        }
        ensureOpen();
        this.destination = this.destination.withDepartment(departmentId);
    }

    public void changeDepartments(final DepartmentId originDepartmentId, final DepartmentId destinationDepartmentId,
                                  final Instant requestedAt) {
        if (!this.requestTimes.isNewRoute(requestedAt)) {
            return;
        }
        ensureActive();
        this.requestTimes = this.requestTimes.withRoute(requestedAt);
        this.origin = this.origin.withDepartment(originDepartmentId);
        this.destination = this.destination.withDepartment(destinationDepartmentId);
    }

    public void transferDepartment(final DepartmentId sourceDepartmentId, final DepartmentId targetDepartmentId,
                                   final Instant requestedAt) {
        changeDepartments(
                sourceDepartmentId.equals(this.origin.departmentId()) ? targetDepartmentId
                        : this.origin.departmentId(),
                sourceDepartmentId.equals(this.destination.departmentId()) ? targetDepartmentId
                        : this.destination.departmentId(),
                requestedAt);
    }

    public void correctAttemptResult(final DeliveryStepId stepId, final DeliveryAttemptResult result) {
        ensureActive();
        step(stepId).correctAttemptResult(result);
    }

    public void reassignStepCarrier(final DeliveryStepId stepId, final DeliveryCarrier newCarrier) {
        ensureActive();
        step(stepId).reassignCarrier(newCarrier);
    }

    public void changeStepComment(final DeliveryStepId stepId, final String comment) {
        step(stepId).changeComment(comment);
    }

    public void attachSignature(final DeliveryStepId stepId, final SignatureId signatureId) {
        step(stepId).attachSignature(signatureId);
    }

    public void ensureRecipientSignature(final boolean recipientSigned) {
        if (this.conditions.signatureRequired() && !recipientSigned) {
            throw new DeliveryModificationException(DeliveryFailure.SIGNATURE_REQUIRED.message());
        }
    }

    public boolean isInDestinationDepartment() {
        return this.destination.departmentId() != null
                && this.destination.departmentId().equals(currentDepartmentId());
    }

    public boolean isOpen() {
        return isActive() || isConsolidated();
    }

    public boolean isReturned() {
        return this.status == DeliveryStatus.CANCELED && this.cancelReason == DeliveryCancelReason.RETURNED;
    }

    public boolean isConsolidated() {
        return this.status == DeliveryStatus.CANCELED && this.cancelReason == DeliveryCancelReason.CONSOLIDATED;
    }

    public boolean isAwaitingCourierAtDestination() {
        return isActive() && this.carrier == null
                && this.destination.method() == DeliveryMethod.COURIER
                && lastStepIs(DeliveryStepStatus.ACCEPTED) && isInDestinationDepartment();
    }

    public void applyPersistedVersion(final Long persistedVersion) {
        this.version = persistedVersion;
    }

    public DeliveryState state() {
        return new DeliveryState(snapshot(), this.requestTimes, this.version);
    }

    public DeliverySnapshot snapshot() {
        return new DeliverySnapshot(deliveryId, target, status, cancelReason, origin, destination, carrier,
                collectedBy, currentDepartmentId(), acceptedAt(), conditions, createdAt, closedAt,
                steps.stream().map(DeliveryStep::snapshot).toList());
    }

    private void cancel(final DeliveryCancelReason reason) {
        this.status = DeliveryStatus.CANCELED;
        this.cancelReason = reason;
    }

    private void close(final DeliveryLocation location, final SignatureId signatureId,
                       final HandoverReceipt handoverReceipt, final DeliveryStepContext context) {
        ensureActive();
        addStep(DeliveryStep.delivered(nextStepNumber(), location, signatureId, handoverReceipt,
                withAssignedCarrier(context)));
        this.status = DeliveryStatus.CLOSED;
        this.closedAt = context.occurredAt();
    }

    private void addStep(final DeliveryStep step) {
        this.steps.add(step);
    }

    private int nextStepNumber() {
        return this.steps.size() + 1;
    }

    private DeliveryStepContext withAssignedCarrier(final DeliveryStepContext context) {
        return context.carrier() != null ? context
                : new DeliveryStepContext(context.userId(), this.carrier, context.occurredAt());
    }

    private DeliveryStep step(final DeliveryStepId stepId) {
        return this.steps.stream()
                .filter(step -> step.hasId(stepId))
                .findFirst()
                .orElseThrow(() -> new DeliveryStepNotFoundException("Delivery step " + stepId.value()
                        + " was not found in delivery " + this.deliveryId.getId()));
    }

    private DeliveryLocation locatedAt(final DeliveryLocationType type) {
        return DeliveryLocation.of(type, currentDepartmentId());
    }

    private DepartmentId currentDepartmentId() {
        return lastAcceptance().map(DeliveryStep::currentDepartmentId).orElse(this.origin.departmentId());
    }

    private LocalDateTime acceptedAt() {
        return lastAcceptance().map(DeliveryStep::occurredAt).orElse(null);
    }

    private Optional<DeliveryStep> lastAcceptance() {
        return this.steps.reversed().stream()
                .filter(step -> step.hasStatus(DeliveryStepStatus.ACCEPTED))
                .findFirst();
    }

    private boolean lastStepIs(final DeliveryStepStatus stepStatus) {
        return this.steps.getLast().hasStatus(stepStatus);
    }

    private void releaseCollection(final DeliveryStepContext context) {
        if (this.collectedBy != null) {
            this.collectedBy = this.collectedBy.release(context.occurredAt());
        }
    }

    private void ensureOpen() {
        if (!isOpen()) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_ACTIVE.message());
        }
    }

    private void ensureActive() {
        if (!isActive()) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_ACTIVE.message());
        }
    }

    private void ensureNotPickedUp() {
        if (this.status != DeliveryStatus.CREATED) {
            throw new DeliveryModificationException(DeliveryFailure.ROUTE_LOCKED.message());
        }
    }

    private boolean isActive() {
        return this.status == DeliveryStatus.CREATED || this.status == DeliveryStatus.IN_PROGRESS;
    }

    private boolean isAssignedTo(final SupplierId supplierId) {
        return Objects.equals(this.carrier == null ? null : this.carrier.supplierId(), supplierId);
    }

    private void ensureCourier(final DeliveryCarrier courier) {
        if (courier == null) {
            throw new DeliveryModificationException(DeliveryFailure.COURIER_REQUIRED.message());
        }
    }
}
