package com.warehouse.logisticsdelivery.domain.model;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryDerivationType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryStepNotFoundException;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryCollection;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryTarget;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Delivery {
    private final DeliveryId deliveryId;
    private final DeliveryTarget target;
    private final ShipmentId shipmentId;
    private final DeliveryType type;
    private final List<DeliveryStep> deliverySteps;
    private final LocalDateTime createdAt;
    private SupplierId supplierId;
    private VehicleId vehicleId;
    private DeliveryStatus deliveryStatus;
    private DeliveryLifecycleStatus status;
    private DepartmentId originDepartmentId;
    private DepartmentId destinationDepartmentId;
    private DepartmentId currentDepartmentId;
    private LocalDateTime currentDepartmentAcceptedAt;
    private PickupMethod pickupMethod;
    private DeliveryMethod method;
    private PickupPointId pickupPointId;
    private PickupPointId deliveryPickupPointId;
    private Boolean signatureRequired;
    private String instructions;
    private LocalDateTime plannedAt;
    private LocalDateTime deliveredAt;
    private String token;
    private DeliveryId replacedByDeliveryId;
    private DeliveryCollection collectedBy;
    private Long version;

    public Delivery(final DeliveryTarget target,
                    final ShipmentId shipmentId,
                    final DeliveryType type,
                    final DepartmentId originDepartmentId,
                    final DepartmentId destinationDepartmentId,
                    final PickupMethod pickupMethod,
                    final DeliveryMethod method,
                    final PickupPointId pickupPointId,
                    final PickupPointId deliveryPickupPointId,
                    final SignatureId signatureId,
                    final Boolean signatureRequired,
                    final UserId userId) {
        this.deliveryId = DeliveryId.generate();
        this.target = target;
        this.shipmentId = shipmentId;
        this.type = type;
        this.deliverySteps = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.deliveryStatus = DeliveryStatus.DEPOT;
        this.status = DeliveryLifecycleStatus.CREATED;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = originDepartmentId;
        this.pickupMethod = pickupMethod;
        this.method = method;
        this.pickupPointId = pickupPointId;
        this.deliveryPickupPointId = deliveryPickupPointId;
        this.signatureRequired = Boolean.TRUE.equals(signatureRequired);
        this.deliverySteps.add(DeliveryStep.created(deliveryId, createdAt, signatureId,
                "", userId));
    }

    public Delivery(final DeliveryId deliveryId,
                    final DeliveryTarget target,
                    final ShipmentId shipmentId,
                    final DeliveryType type,
                    final List<DeliveryStep> deliverySteps,
                    final LocalDateTime createdAt,
                    final SupplierId supplierId,
                    final VehicleId vehicleId,
                    final DeliveryStatus deliveryStatus,
                    final DeliveryLifecycleStatus status,
                    final DepartmentId originDepartmentId,
                    final DepartmentId destinationDepartmentId,
                    final DepartmentId currentDepartmentId,
                    final LocalDateTime currentDepartmentAcceptedAt,
                    final PickupMethod pickupMethod,
                    final DeliveryMethod method,
                    final PickupPointId pickupPointId,
                    final PickupPointId deliveryPickupPointId,
                    final Boolean signatureRequired,
                    final String instructions,
                    final LocalDateTime plannedAt,
                    final LocalDateTime deliveredAt,
                    final String token,
                    final DeliveryId replacedByDeliveryId,
                    final DeliveryCollection collectedBy,
                    final Long version) {
        this.deliveryId = deliveryId;
        this.target = target;
        this.shipmentId = shipmentId;
        this.type = type;
        this.deliverySteps = new ArrayList<>(deliverySteps);
        this.createdAt = createdAt;
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
        this.deliveryStatus = deliveryStatus;
        this.status = status;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = currentDepartmentId;
        this.currentDepartmentAcceptedAt = currentDepartmentAcceptedAt;
        this.pickupMethod = pickupMethod;
        this.method = method;
        this.pickupPointId = pickupPointId;
        this.deliveryPickupPointId = deliveryPickupPointId;
        this.signatureRequired = signatureRequired;
        this.instructions = instructions;
        this.plannedAt = plannedAt;
        this.deliveredAt = deliveredAt;
        this.token = token;
        this.replacedByDeliveryId = replacedByDeliveryId;
        this.collectedBy = collectedBy;
        this.version = version;
    }

    public static Delivery forPallet(final DeliveryTarget target, final DepartmentId originDepartmentId,
                                     final DepartmentId destinationDepartmentId, final UserId userId) {
        if (target.type() != DeliveryTargetType.PALLET) {
            throw new DeliveryModificationException("Pallet delivery requires pallet target");
        }
        return new Delivery(target, null, DeliveryType.OUTBOUND, originDepartmentId, destinationDepartmentId, null,
                DeliveryMethod.COURIER, null, null, null, false, userId);
    }

    public static Delivery derivedFrom(final Delivery source, final ShipmentId shipmentId,
                                       final DeliveryDerivationType derivationType,
                                       final DepartmentId destinationDepartmentId,
                                       final Boolean signatureRequired, final UserId userId) {
        final DeliveryTarget target = DeliveryTarget.shipment(shipmentId);
        if (derivationType.reversesRoute()) {
            return new Delivery(target, shipmentId, DeliveryType.OUTBOUND, source.destinationDepartmentId,
                    Objects.requireNonNullElse(destinationDepartmentId, source.originDepartmentId),
                    PickupMethod.DEPARTMENT, DeliveryMethod.COURIER, null, null, null, signatureRequired, userId);
        }
        return new Delivery(target, shipmentId, DeliveryType.OUTBOUND, source.originDepartmentId,
                Objects.requireNonNullElse(destinationDepartmentId, source.destinationDepartmentId),
                source.pickupMethod, source.method, source.pickupPointId,
                source.deliveryPickupPointId, null, signatureRequired, userId);
    }

    public void assignSupplier(final SupplierId supplierId, final VehicleId vehicleId) {
        if (Objects.equals(this.supplierId, supplierId) && Objects.equals(this.vehicleId, vehicleId)) {
            return;
        }
        ensureCanBeModified();
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
        markAsModified();
    }

    public void assignCourier(final SupplierId supplierId, final VehicleId vehicleId) {
        if (this.supplierId != null) {
            return;
        }
        if (!isAwaitingCourierAtDestination()) {
            throw new DeliveryModificationException("Delivery " + deliveryId.getId()
                    + " is not awaiting a courier in its destination department");
        }
        assignSupplier(supplierId, vehicleId);
    }

    public void collectBy(final SupplierId supplierId, final VehicleId vehicleId) {
        ensureCanBeModified();
        this.collectedBy = DeliveryCollection.startedBy(supplierId, vehicleId);
        if (this.supplierId == null || this.supplierId.equals(supplierId)) {
            assignSupplier(supplierId, vehicleId);
        }
        markAsModified();
    }

    public boolean isInDestinationDepartment() {
        return this.destinationDepartmentId != null && this.destinationDepartmentId.equals(this.currentDepartmentId);
    }

    public boolean isAwaitingCourierAtDestination() {
        return isActive()
                && this.supplierId == null
                && this.target.type() == DeliveryTargetType.SHIPMENT
                && this.method == DeliveryMethod.COURIER
                && this.deliveryStatus == DeliveryStatus.DEPOT
                && this.destinationDepartmentId != null
                && this.destinationDepartmentId.equals(this.currentDepartmentId)
                && this.currentDepartmentAcceptedAt != null
                && lastStepStatus() == DeliveryStatus.DEPOT;
    }

    public LocalDateTime getCurrentDepartmentSince() {
        if (this.currentDepartmentAcceptedAt != null) {
            return this.currentDepartmentAcceptedAt;
        }
        DepartmentId department = null;
        LocalDateTime since = this.createdAt;
        for (final DeliveryStep step : this.deliverySteps) {
            if (step.departmentId() != null && !step.departmentId().equals(department)) {
                department = step.departmentId();
                since = step.attemptedAt();
            }
        }
        return since;
    }

    public void transferToSupplier(final SupplierId currentSupplierId, final SupplierId nextSupplierId,
                                   final VehicleId nextVehicleId) {
        if (!isActive() || !Objects.equals(this.supplierId, currentSupplierId)) {
            return;
        }
        assignSupplier(nextSupplierId, nextVehicleId);
    }

    public void unassignSupplier() {
        assignSupplier(null, null);
    }

    public void changeRoute(final DepartmentId originDepartmentId,
                            final DepartmentId destinationDepartmentId,
                            final PickupMethod pickupMethod,
                            final PickupPointId pickupPointId,
                            final PickupPointId deliveryPickupPointId) {
        if (Objects.equals(this.originDepartmentId, originDepartmentId)
                && Objects.equals(this.destinationDepartmentId, destinationDepartmentId)
                && Objects.equals(this.pickupMethod, pickupMethod)
                && Objects.equals(this.pickupPointId, pickupPointId)
                && Objects.equals(this.deliveryPickupPointId, deliveryPickupPointId)) {
            return;
        }
        ensureCanBeModified();
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.pickupMethod = pickupMethod;
        this.pickupPointId = pickupPointId;
        this.deliveryPickupPointId = deliveryPickupPointId;
        relocateTo(resolveCurrentDepartmentId());
        markAsModified();
    }

    public void changeDepartments(final DepartmentId originDepartmentId,
                                  final DepartmentId destinationDepartmentId) {
        changeRoute(originDepartmentId, destinationDepartmentId, this.pickupMethod, this.pickupPointId,
                this.deliveryPickupPointId);
    }

    public void changeDestinationDepartment(final DepartmentId destinationDepartmentId) {
        if (this.target.type() != DeliveryTargetType.SHIPMENT || this.method != DeliveryMethod.COURIER
                || destinationDepartmentId == null || destinationDepartmentId.equals(this.destinationDepartmentId)) {
            return;
        }
        ensureCanBeModified();
        this.destinationDepartmentId = destinationDepartmentId;
        markAsModified();
    }

    public void assignDestinationDepartment(final DepartmentId destinationDepartmentId) {
        if (this.target.type() != DeliveryTargetType.SHIPMENT || this.method != DeliveryMethod.COURIER) {
            throw new DeliveryModificationException(
                    "Destination department can be resolved only for courier shipment deliveries");
        }
        if (Objects.equals(this.destinationDepartmentId, destinationDepartmentId)) {
            return;
        }
        ensureCanBeModified();
        this.destinationDepartmentId = destinationDepartmentId;
        markAsModified();
    }

    public void changeConditions(final DeliveryMethod method,
                                 final Boolean signatureRequired,
                                 final String instructions,
                                 final LocalDateTime plannedAt) {
        if (method == null) {
            throw new DeliveryModificationException("Delivery method is required");
        }
        if (Objects.equals(this.method, method)
                && Objects.equals(this.signatureRequired, signatureRequired)
                && Objects.equals(this.instructions, instructions)
                && Objects.equals(this.plannedAt, plannedAt)) {
            return;
        }
        ensureCanBeModified();
        this.method = method;
        this.signatureRequired = Boolean.TRUE.equals(signatureRequired);
        this.instructions = instructions;
        this.plannedAt = plannedAt;
        markAsModified();
    }

    public void commentStep(final int stepNumber, final String comment) {
        step(stepNumber).changeComment(comment);
    }

    public void correctStepStatus(final int stepNumber, final DeliveryStatus correctedStatus) {
        ensureCanBeModified();
        final DeliveryStep step = step(stepNumber);
        if (step.hasStatus(correctedStatus)) {
            return;
        }
        step.correctStatus(correctedStatus);
        markAsModified();
    }

    public void attachStepSignature(final int stepNumber, final SignatureId signatureId) {
        ensureCanBeModified();
        final DeliveryStep step = step(stepNumber);
        step.ensureSignatureCanBeAttached();
        if (step.hasSignature(signatureId)) {
            return;
        }
        step.attachSignature(signatureId);
        markAsModified();
    }

    public void reassignStepCarrier(final int stepNumber, final SupplierId supplierId, final VehicleId vehicleId) {
        ensureCanBeModified();
        final DeliveryStep step = step(stepNumber);
        if (step.hasCarrier(supplierId, vehicleId)) {
            return;
        }
        step.reassignCarrier(supplierId, vehicleId);
        markAsModified();
    }

    public void recordAttempt(final DeliveryStatus attemptStatus, final UserId userId, final SupplierId supplierId,
                              final DepartmentId departmentId, final VehicleId vehicleId, final String comment,
                              final String token) {
        addStep(DeliveryStep.attempt(deliveryId, attemptStatus, userId, supplierId, departmentId, vehicleId, comment,
                token, deliverySteps.size()));
    }

    public void sendOut(final UserId userId) {
        if (lastStepStatus() == DeliveryStatus.DELIVERY) {
            return;
        }
        if (this.supplierId == null) {
            throw new DeliveryModificationException("Delivery " + deliveryId.getId()
                    + " cannot be sent out without an assigned courier");
        }
        addStep(DeliveryStep.attempt(deliveryId, DeliveryStatus.DELIVERY, userId, supplierId, currentDepartmentId,
                vehicleId, null, null, deliverySteps.size()));
        releaseCollection();
        markAsModified();
    }

    public void complete(final SupplierId supplierId, final UserId userId, final DepartmentId departmentId) {
        complete(supplierId, userId, departmentId, null, null);
    }

    public void complete(final SupplierId supplierId, final UserId userId, final DepartmentId departmentId,
                         final SignatureId signatureId, final HandoverReceipt handoverReceipt) {
        ensureCanBeModified();
        final DeliveryStep completionStep = DeliveryStep.complete(deliveryId, supplierId, userId, departmentId,
                handoverReceipt, deliverySteps.size());
        completionStep.attachSignature(signatureId);
        addStep(completionStep);
        markAsCompleted();
    }

    public void replaceByPalletDelivery(final DeliveryId palletDeliveryId, final UserId userId) {
        if (!isActive()) {
            return;
        }
        addStep(DeliveryStep.attempt(deliveryId, deliveryStatus, userId, supplierId, null, vehicleId,
                DeliveryCommentCode.REPLACED_BY_PALLET_DELIVERY, deliverySteps.size()));
        this.replacedByDeliveryId = palletDeliveryId;
        markAsCanceled();
    }

    public void reopenPalletDelivery(final DepartmentId originDepartmentId,
                                     final DepartmentId destinationDepartmentId) {
        if (target.type() != DeliveryTargetType.PALLET || status != DeliveryLifecycleStatus.CANCELED) {
            return;
        }
        markAsModified();
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        relocateTo(resolveCurrentDepartmentId());
    }

    public static Delivery continuedAfterPalletUnloading(final Delivery replaced, final DepartmentId unloadDepartmentId,
                                                         final UserId userId) {
        final DepartmentId originDepartmentId = replaced.originDepartmentId != null
                ? replaced.originDepartmentId
                : unloadDepartmentId;
        return continuedAfterPallet(replaced, originDepartmentId, unloadDepartmentId,
                DeliveryCommentCode.UNLOADED_FROM_PALLET, userId);
    }

    public static Delivery continuedAfterPalletLoadingReverted(final Delivery replaced, final UserId userId) {
        return continuedAfterPallet(replaced, replaced.originDepartmentId, replaced.originDepartmentId,
                DeliveryCommentCode.PALLET_LOADING_REVERTED, userId);
    }

    private static Delivery continuedAfterPallet(final Delivery replaced, final DepartmentId originDepartmentId,
                                                 final DepartmentId stepDepartmentId,
                                                 final DeliveryCommentCode commentCode, final UserId userId) {
        if (replaced.status != DeliveryLifecycleStatus.CANCELED || replaced.replacedByDeliveryId == null) {
            throw new DeliveryModificationException("Only delivery replaced by pallet delivery can be continued");
        }
        final Delivery delivery = new Delivery(replaced.target, replaced.shipmentId, replaced.type, originDepartmentId,
                replaced.destinationDepartmentId, replaced.pickupMethod, replaced.method, replaced.pickupPointId,
                replaced.deliveryPickupPointId, null, replaced.signatureRequired, userId);
        delivery.instructions = replaced.instructions;
        delivery.plannedAt = replaced.plannedAt;
        delivery.addStep(DeliveryStep.attempt(delivery.deliveryId, delivery.deliveryStatus, userId, null,
                stepDepartmentId, null, commentCode, delivery.deliverySteps.size()));
        return delivery;
    }

    public void markAsCanceled() {
        if (status == DeliveryLifecycleStatus.COMPLETED) {
            throw new DeliveryModificationException("Completed delivery cannot be canceled");
        }
        this.status = DeliveryLifecycleStatus.CANCELED;
    }

    public boolean isActive() {
        return status != DeliveryLifecycleStatus.CANCELED && status != DeliveryLifecycleStatus.COMPLETED;
    }

    public void ensureRecipientSignature(final boolean recipientSigned) {
        if (Boolean.TRUE.equals(signatureRequired) && !recipientSigned) {
            throw new DeliveryModificationException("Recipient signature is required for this delivery");
        }
    }

    public DeliverySnapshot snapshot() {
        return new DeliverySnapshot(deliveryId, target, shipmentId, type, createdAt, supplierId, vehicleId,
                deliveryStatus, status, originDepartmentId, destinationDepartmentId, currentDepartmentId, pickupMethod,
                method,
                pickupPointId, deliveryPickupPointId, signatureRequired, instructions, plannedAt, deliveredAt, token,
                deliverySteps.stream().map(DeliveryStep::snapshot).toList(), collectedBy);
    }

    public Long getVersion() {
        return version;
    }

    public void applyPersistedVersion(final Long persistedVersion) {
        this.version = persistedVersion;
    }

    public DeliveryCollection getCollectedBy() {
        return collectedBy;
    }

    public DeliveryId getReplacedByDeliveryId() {
        return replacedByDeliveryId;
    }

    public List<DeliveryStep> getDeliverySteps() {
        return List.copyOf(deliverySteps);
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }

    public DeliveryTarget getTarget() {
        return target;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DeliveryType getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public VehicleId getVehicleId() {
        return vehicleId;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public DeliveryLifecycleStatus getStatus() {
        return status;
    }

    public DepartmentId getOriginDepartmentId() {
        return originDepartmentId;
    }

    public DepartmentId getDestinationDepartmentId() {
        return destinationDepartmentId;
    }

    public DepartmentId getCurrentDepartmentId() {
        return currentDepartmentId;
    }

    public LocalDateTime getCurrentDepartmentAcceptedAt() {
        return currentDepartmentAcceptedAt;
    }

    public PickupMethod getPickupMethod() {
        return pickupMethod;
    }

    public DeliveryMethod getMethod() {
        return method;
    }

    public PickupPointId getPickupPointId() {
        return pickupPointId;
    }

    public PickupPointId getDeliveryPickupPointId() {
        return deliveryPickupPointId;
    }

    public Boolean getSignatureRequired() {
        return signatureRequired;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDateTime getPlannedAt() {
        return plannedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public String getToken() {
        return token;
    }

    private DeliveryStep step(final int stepNumber) {
        return deliverySteps.stream()
                .filter(deliveryStep -> deliveryStep.deliveryStep() == stepNumber)
                .findFirst()
                .orElseThrow(() -> new DeliveryStepNotFoundException("Delivery step " + stepNumber
                        + " was not found in delivery " + deliveryId.getId()));
    }

    private void addStep(final DeliveryStep deliveryStep) {
        ensureCanBeModified();
        deliverySteps.add(deliveryStep);
        relocateTo(resolveCurrentDepartmentId());
    }

    private DeliveryStatus lastStepStatus() {
        return this.deliverySteps.isEmpty() ? this.deliveryStatus
                : this.deliverySteps.getLast().deliveryStatus();
    }

    private DepartmentId resolveCurrentDepartmentId() {
        return deliverySteps.stream()
                .map(DeliveryStep::departmentId)
                .filter(Objects::nonNull)
                .reduce((first, second) -> second)
                .orElse(originDepartmentId);
    }

    private void markAsModified() {
        this.status = DeliveryLifecycleStatus.MODIFIED;
    }

    private void markAsCompleted() {
        this.status = DeliveryLifecycleStatus.COMPLETED;
        this.deliveryStatus = DeliveryStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    private void ensureCanBeModified() {
        if (!isActive()) {
            throw new DeliveryModificationException("Delivery cannot be modified when its status is " + status);
        }
    }

    public void acceptAtDepartment(final DepartmentId departmentId, final UserId userId) {
        acceptAtDepartment(departmentId, userId, null);
    }

    public void acceptAtDepartment(final DepartmentId departmentId, final UserId userId,
                                   final SupplierId deliveringSupplierId) {
        ensureCanBeModified();
        relocateTo(departmentId);
        releaseCollection();
        if (lastStepStatus() == DeliveryStatus.DELIVERY) {
            final SupplierId supplierIdAtDepartment = deliveringSupplierId == null
                    ? supplierId : deliveringSupplierId;
            addStep(DeliveryStep.attempt(deliveryId, DeliveryStatus.DEPOT, userId, supplierIdAtDepartment,
                    departmentId, vehicleId, null, null, deliverySteps.size()));
            this.currentDepartmentAcceptedAt = null;
        }
        if (this.currentDepartmentAcceptedAt == null) {
            this.currentDepartmentAcceptedAt = LocalDateTime.now();
        }
        markAsModified();
    }

    private void releaseCollection() {
        if (this.collectedBy != null) {
            this.collectedBy = this.collectedBy.release();
        }
    }

    private void relocateTo(final DepartmentId departmentId) {
        if (!Objects.equals(this.currentDepartmentId, departmentId)) {
            this.currentDepartmentAcceptedAt = null;
        }
        this.currentDepartmentId = departmentId;
    }
}
