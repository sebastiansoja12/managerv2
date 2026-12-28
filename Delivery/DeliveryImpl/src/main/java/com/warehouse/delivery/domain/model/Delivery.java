package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.*;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;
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
        this.version = state.version();
    }

    Delivery(final DeliveryId deliveryId, final CreateDeliveryCommand command,
             final LocalDateTime createdAt) {
        this.deliveryId = deliveryId;
        this.target = command.target();
        this.createdAt = createdAt;
        this.status = DeliveryStatus.CREATED;
        this.origin = command.origin();
        this.destination = command.destination();
        this.carrier = command.carrier();
        this.conditions = command.conditions();
        this.steps = new ArrayList<>();
        this.steps.add(DeliveryStep.of(1, DeliveryStepStatus.CREATED, command.origin().location(),
                new DeliveryStepContext(command.userId(), null, createdAt)));
    }

    public static Delivery rehydrate(final DeliveryState state) {
        return new Delivery(state);
    }

    public void notifyCollected(final DeliveryStepContext context) {
        ensureActive();
        final DeliveryCarrier collector = context.carrier();
        ensureCourier(collector);
        if (lastStepIs(DeliveryStepStatus.COLLECTED) && this.collectedBy.isHeldBy(collector)) {
            return;
        }
        if (this.carrier == null || this.carrier.supplierId().equals(collector.supplierId())) {
            this.carrier = collector;
        }
        this.collectedBy = DeliveryCollection.startedBy(collector, context.occurredAt());
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.COLLECTED,
                locatedAt(DeliveryLocationType.COURIER), withAssignedCarrier(context)));
    }

    public void notifyAcceptedAtDepartment(final DepartmentId departmentId, final DeliveryStepContext context) {
        ensureActive();
        if (lastStepIs(DeliveryStepStatus.ACCEPTED) && Objects.equals(currentDepartmentId(), departmentId)) {
            return;
        }
        releaseCollection(context);
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.ACCEPTED,
                DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId), withAssignedCarrier(context)));
    }

    public void notifySentOut(final DeliveryStepContext context) {
        ensureActive();
        if (lastStepIs(DeliveryStepStatus.OUT_FOR_DELIVERY)) {
            return;
        }
        ensureCourier(this.carrier);
        releaseCollection(context);
        addStep(DeliveryStep.of(nextStepNumber(), DeliveryStepStatus.OUT_FOR_DELIVERY,
                locatedAt(DeliveryLocationType.COURIER), withAssignedCarrier(context)));
    }

    public void notifyAttemptFailed(final DeliveryAttemptResult result, final String comment,
                                    final DeliveryStepContext context) {
        ensureActive();
        addStep(DeliveryStep.failedAttempt(nextStepNumber(), locatedAt(DeliveryLocationType.RECIPIENT), result, comment,
                withAssignedCarrier(context)));
    }

    public void notifyDelivered(final SignatureId signatureId, final HandoverReceipt handoverReceipt,
                                final DeliveryStepContext context) {
        ensureActive();
        final DeliveryLocation location = isShipment() ? this.destination.location()
                : DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, this.destination.departmentId());
        addStep(DeliveryStep.delivered(nextStepNumber(), location, signatureId, handoverReceipt,
                withAssignedCarrier(context)));
        this.status = DeliveryStatus.CLOSED;
        this.closedAt = context.occurredAt();
    }

    public void notifyCanceled(final DeliveryCancelReason reason) {
        if (this.status == DeliveryStatus.CANCELED) {
            return;
        }
        if (this.status == DeliveryStatus.CLOSED) {
            throw new DeliveryModificationException(DeliveryFailure.CLOSED.message());
        }
        if (reason == null) {
            throw new DeliveryModificationException(DeliveryFailure.CANCEL_REASON_REQUIRED.message());
        }
        this.status = DeliveryStatus.CANCELED;
        this.cancelReason = reason;
    }

    public void assignCourier(final DeliveryCarrier newCarrier) {
        ensureActive();
        this.carrier = newCarrier;
    }

    public void changePlan(final DeliveryOrigin newOrigin, final DeliveryDestination newDestination,
                           final DeliveryConditions newConditions) {
        ensureActive();
        this.origin = newOrigin;
        this.destination = newDestination;
        this.conditions = newConditions;
    }

    public void changeDestinationDepartment(final DepartmentId departmentId) {
        if (departmentId == null || !isShipment() || this.destination.method() != DeliveryMethod.COURIER) {
            return;
        }
        ensureActive();
        this.destination = this.destination.withDepartment(departmentId);
    }

    public void correctAttemptResult(final int stepNumber, final DeliveryAttemptResult result) {
        ensureActive();
        step(stepNumber).correctAttemptResult(result);
    }

    public void reassignStepCarrier(final int stepNumber, final DeliveryCarrier newCarrier) {
        ensureActive();
        step(stepNumber).reassignCarrier(newCarrier);
    }

    public void changeStepComment(final int stepNumber, final String comment) {
        step(stepNumber).changeComment(comment);
    }

    public void attachSignature(final int stepNumber, final SignatureId signatureId) {
        step(stepNumber).attachSignature(signatureId);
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

    public boolean isAwaitingCourierAtDestination() {
        return isActive() && this.carrier == null && isShipment()
                && this.destination.method() == DeliveryMethod.COURIER
                && lastStepIs(DeliveryStepStatus.ACCEPTED) && isInDestinationDepartment();
    }

    public void applyPersistedVersion(final Long persistedVersion) {
        this.version = persistedVersion;
    }

    public DeliveryState state() {
        return new DeliveryState(snapshot(), this.version);
    }

    public DeliverySnapshot snapshot() {
        return new DeliverySnapshot(deliveryId, target, status, cancelReason, origin, destination, carrier,
                collectedBy, currentDepartmentId(), acceptedAt(), conditions, createdAt, closedAt,
                steps.stream().map(DeliveryStep::snapshot).toList());
    }

    private void addStep(final DeliveryStep step) {
        this.steps.add(step);
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    private int nextStepNumber() {
        return this.steps.size() + 1;
    }

    private DeliveryStepContext withAssignedCarrier(final DeliveryStepContext context) {
        return context.carrier() != null ? context
                : new DeliveryStepContext(context.userId(), this.carrier, context.occurredAt());
    }

    private DeliveryStep step(final int stepNumber) {
        return this.steps.stream()
                .filter(step -> step.hasNumber(stepNumber))
                .findFirst()
                .orElseThrow(() -> new DeliveryStepNotFoundException("Delivery step " + stepNumber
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

    private boolean isShipment() {
        return this.target.type() == DeliveryTargetType.SHIPMENT;
    }

    private void releaseCollection(final DeliveryStepContext context) {
        if (this.collectedBy != null) {
            this.collectedBy = this.collectedBy.release(context.occurredAt());
        }
    }

    private void ensureActive() {
        if (!isActive()) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_ACTIVE.message());
        }
    }

    private boolean isActive() {
        return this.status == DeliveryStatus.CREATED || this.status == DeliveryStatus.IN_PROGRESS;
    }

    private void ensureCourier(final DeliveryCarrier courier) {
        if (courier == null) {
            throw new DeliveryModificationException(DeliveryFailure.COURIER_REQUIRED.message());
        }
    }
}
