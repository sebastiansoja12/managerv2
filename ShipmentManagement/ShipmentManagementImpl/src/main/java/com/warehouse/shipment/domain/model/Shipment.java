package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.*;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.vo.*;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;


public class Shipment {

    private final ShipmentId shipmentId;

    private Party sender;

    private Party recipient;

    private ShipmentStatus shipmentStatus;

    private ShipmentType shipmentType;

    private ShipmentId shipmentRelatedId;

    private final Money price;

    private final LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime acceptedAt;

    private LocalDateTime cancelledAt;

    private CancellationReason cancellationReason;

    private Boolean locked;

    private Boolean signatureRequired;

    private ShipmentPriority shipmentPriority;

    private ShipmentServiceLevel serviceLevel;

    private PackagingType packagingType;

    private final TrackingNumber trackingNumber;

    private final ExternalId<UUID> externalShipmentId;

    private Dimensions dimensions;

    private Weight weight;

    private final CustomerReference customerReference;

    private final String contentDescription;

    private final Money declaredValue;

    private final ShipmentSource source;

    private PaymentState paymentState;

    private PriceQuoteId priceQuoteId;

    private BillingCustomerId billingCustomerId;

    private boolean incidentOpen;

    private Long version;

    Shipment(final ShipmentId shipmentId,
             final Party sender,
             final Party recipient,
             final ShipmentStatus shipmentStatus,
             final ShipmentType shipmentType,
             final ShipmentId shipmentRelatedId,
             final Money price,
             final LocalDateTime createdAt,
             final LocalDateTime updatedAt,
             final Boolean locked,
             final boolean signatureRequired,
             final ShipmentPriority shipmentPriority,
             final TrackingNumber trackingNumber,
             final ExternalId<UUID> externalShipmentId,
             final LocalDateTime acceptedAt,
             final LocalDateTime cancelledAt,
             final CancellationReason cancellationReason,
             final Dimensions dimensions,
             final Weight weight,
             final CustomerReference customerReference,
             final String contentDescription,
             final Money declaredValue,
             final ShipmentServiceLevel serviceLevel,
             final PackagingType packagingType,
             final ShipmentSource source,
             final PaymentState paymentState,
             final PriceQuoteId priceQuoteId,
             final BillingCustomerId billingCustomerId,
             final boolean incidentOpen,
             final Long version) {
        this.shipmentId = Objects.requireNonNull(shipmentId, "shipmentId is required");
        this.shipmentStatus = Objects.requireNonNull(shipmentStatus, "shipmentStatus is required");
        if (ShipmentType.CHILD.equals(shipmentType) && shipmentRelatedId == null) {
            throw new IllegalStateException("Child shipment " + shipmentId.getValue()
                    + " must reference its related shipment");
        }
        if (shipmentId.equals(shipmentRelatedId)) {
            throw new IllegalStateException("Shipment " + shipmentId.getValue() + " cannot be related to itself");
        }
        this.sender = sender;
        this.recipient = recipient;
        this.shipmentType = shipmentType;
        this.shipmentRelatedId = shipmentRelatedId;
        this.price = price;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.locked = locked;
        this.signatureRequired = signatureRequired;
        this.shipmentPriority = shipmentPriority;
        this.trackingNumber = trackingNumber;
        this.externalShipmentId = externalShipmentId;
        this.acceptedAt = acceptedAt;
        this.cancelledAt = cancelledAt;
        this.cancellationReason = cancellationReason;
        this.dimensions = dimensions;
        this.weight = weight;
        this.customerReference = customerReference;
        this.contentDescription = contentDescription;
        this.declaredValue = declaredValue;
        this.serviceLevel = serviceLevel == null ? ShipmentServiceLevel.STANDARD : serviceLevel;
        this.packagingType = packagingType;
        this.source = source;
        this.paymentState = paymentState;
        this.priceQuoteId = priceQuoteId;
        this.billingCustomerId = billingCustomerId;
        this.incidentOpen = incidentOpen;
        this.version = version;
    }

    public static Shipment rehydrate(final ShipmentId shipmentId,
                                     final Party sender,
                                     final Party recipient,
                                     final ShipmentStatus shipmentStatus,
                                     final ShipmentType shipmentType,
                                     final ShipmentId shipmentRelatedId,
                                     final Money price,
                                     final LocalDateTime createdAt,
                                     final LocalDateTime updatedAt,
                                     final Boolean locked,
                                     final boolean signatureRequired,
                                     final ShipmentPriority shipmentPriority,
                                     final TrackingNumber trackingNumber,
                                     final ExternalId<UUID> externalShipmentId,
                                     final LocalDateTime acceptedAt,
                                     final LocalDateTime cancelledAt,
                                     final CancellationReason cancellationReason,
                                     final Dimensions dimensions,
                                     final Weight weight,
                                     final CustomerReference customerReference,
                                     final String contentDescription,
                                     final Money declaredValue,
                                     final ShipmentServiceLevel serviceLevel,
                                     final PackagingType packagingType,
                                     final ShipmentSource source,
                                     final PaymentState paymentState,
                                     final PriceQuoteId priceQuoteId,
                                     final BillingCustomerId billingCustomerId,
                                     final boolean incidentOpen,
                                     final Long version) {
        return new Shipment(shipmentId, sender, recipient, shipmentStatus, shipmentType, shipmentRelatedId, price,
                createdAt, updatedAt, locked, signatureRequired, shipmentPriority, trackingNumber,
                externalShipmentId, acceptedAt, cancelledAt, cancellationReason, dimensions, weight,
                customerReference, contentDescription, declaredValue, serviceLevel, packagingType, source,
                paymentState, priceQuoteId, billingCustomerId, incidentOpen, version);
    }

	public ShipmentSnapshot snapshot() {
		return new ShipmentSnapshot(shipmentId, sender, recipient,
				shipmentStatus, shipmentType, shipmentRelatedId, price, createdAt, updatedAt, locked, signatureRequired,
				shipmentPriority, trackingNumber, externalShipmentId, acceptedAt, cancelledAt, cancellationReason, dimensions, weight, customerReference,
				contentDescription, declaredValue, serviceLevel, packagingType, source, paymentState, priceQuoteId,
				billingCustomerId, incidentOpen);
	}

    public Party getSender() {
        return sender;
    }

    public Party getRecipient() {
        return recipient;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public ShipmentType getShipmentType() {
        return shipmentType;
    }

    public ShipmentId getShipmentRelatedId() {
        return shipmentRelatedId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public CancellationReason getCancellationReason() {
        return cancellationReason;
    }

    public Boolean isLocked() {
        return locked;
    }

    public Money getPrice() {
        return price;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public Boolean getLocked() {
        return locked;
    }

    public Boolean getSignatureRequired() {
        return signatureRequired;
    }

    public ShipmentPriority getShipmentPriority() {
        return shipmentPriority;
    }

    public TrackingNumber getTrackingNumber() {
        return trackingNumber;
    }

    public ExternalId<UUID> getExternalShipmentId() {
        return externalShipmentId;
    }

    public Dimensions getDimensions() {
        return dimensions;
    }

    public Weight getWeight() {
        return weight;
    }

    public CustomerReference getCustomerReference() {
        return customerReference;
    }

    public String getContentDescription() {
        return contentDescription;
    }

    public Money getDeclaredValue() {
        return declaredValue;
    }

    public ShipmentServiceLevel getServiceLevel() { return serviceLevel; }

    public PackagingType getPackagingType() { return packagingType; }

    public ShipmentSource getSource() {
        return source;
    }

    public PaymentState getPaymentState() {
        return paymentState;
    }

    public PriceQuoteId getPriceQuoteId() {
        return priceQuoteId;
    }

    public BillingCustomerId getBillingCustomerId() {
        return billingCustomerId;
    }

    public Long getVersion() {
        return version;
    }

    public boolean isIncidentOpen() {
        return incidentOpen;
    }

    public void applyPersistedVersion(final Long persistedVersion) {
        this.version = persistedVersion;
    }

    public void lockShipment() {
        ensureShipmentIsNotLost();
        this.locked = true;
        markAsModified();
    }

    public void changeSender(final Party sender) {
        ensureCanBeModified();
        this.sender = Objects.requireNonNull(sender, "sender is required");
        markAsModified();
    }

    public void changeRecipient(final Party recipient) {
        ensureCanBeModified();
        this.recipient = Objects.requireNonNull(recipient, "recipient is required");
        markAsModified();
    }

    public void changeToChildShipment(final ShipmentId parentShipmentId) {
        ensurePaid();
        ensureShipmentIsActive();
        ensureShipmentIsNotCanceled();
        ensureValidRelatedShipment(parentShipmentId);
        this.shipmentType = ShipmentType.CHILD;
        this.shipmentRelatedId = parentShipmentId;
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.REDIRECT;
        markAsModified();
    }

    public void changeToParentShipment() {
        ensureShipmentIsActive();
        ensureShipmentIsNotCanceled();
        if (!ShipmentType.CHILD.equals(this.shipmentType)) {
            return;
        }
        this.shipmentType = ShipmentType.PARENT;
        this.shipmentRelatedId = null;
        this.locked = false;
        markAsModified();
    }

    public void notifyRelatedShipmentRedirected(final ShipmentId relatedShipmentId) {
        ensurePaid();
        ensureShipmentIsActive();
        ensureShipmentIsNotCanceled();
        ensureValidRelatedShipment(relatedShipmentId);
        ensureStatusCanChangeTo(ShipmentStatus.REDIRECT, inTransitStatuses());
        this.shipmentRelatedId = relatedShipmentId;
        this.shipmentType = ShipmentType.CHILD;
        this.shipmentStatus = ShipmentStatus.REDIRECT;
        this.locked = true;
        markAsModified();
    }

    public void changeSignatureRequired(final boolean signatureRequired) {
        ensureCanBeModified();
        this.signatureRequired = signatureRequired;
        markAsModified();
    }

    public void changeShipmentPriority(final ShipmentPriority shipmentPriority) {
        ensureCanBeModified();
        this.shipmentPriority = shipmentPriority;
        markAsModified();
    }

    public void changeServiceLevel(final ShipmentServiceLevel serviceLevel) {
        ensureCanBeModified();
        if (serviceLevel != null) {
            this.serviceLevel = serviceLevel;
            markAsModified();
        }
    }

    public void changePackagingType(final PackagingType packagingType) {
        ensureCanBeModified();
        if (packagingType != null) {
            this.packagingType = packagingType;
            markAsModified();
        }
    }

    public void notifyShipmentSent() {
        ensurePaid();
        ensureShipmentIsActive();
        ensureShipmentIsNotCanceled();
        ensureStatusCanChangeTo(ShipmentStatus.SENT, sendableStatuses());
        this.shipmentStatus = ShipmentStatus.SENT;
        markAsModified();
    }

    public void notifyShipmentReturned(final ShipmentId returnShipmentId) {
        validateReturnRequest();
        ensureValidRelatedShipment(returnShipmentId);
        this.shipmentStatus = ShipmentStatus.RETURN;
        linkToReturnShipment(returnShipmentId);
    }

    public void markAsUndeliverable() {
        ensureShipmentIsNotLost();
        if (this.shipmentStatus != ShipmentStatus.SENT
                && this.shipmentStatus != ShipmentStatus.ACCEPTED
                && this.shipmentStatus != ShipmentStatus.OUT_FOR_DELIVERY
                && this.shipmentStatus != ShipmentStatus.HANDOVER) {
            throw new ShipmentModificationException("Cannot mark shipment as undeliverable in current status");
        }
        this.shipmentStatus = ShipmentStatus.UNDELIVERABLE;
        markAsModified();
    }

    public void markAsLost() {
        if (ShipmentStatus.LOST.equals(this.shipmentStatus)) {
            return;
        }
        if (ShipmentStatus.DELIVERY.equals(this.shipmentStatus) || ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot mark shipment as lost in current status");
        }
        this.shipmentStatus = ShipmentStatus.LOST;
        markAsModified();
    }

    public void notifyIncidentOpened() {
        if (this.incidentOpen) {
            return;
        }
        this.incidentOpen = true;
        markAsModified();
    }

    public void notifyIncidentClosed() {
        if (!this.incidentOpen) {
            return;
        }
        this.incidentOpen = false;
        markAsModified();
    }

    public void acceptAfterFound() {
        if (!ShipmentStatus.LOST.equals(this.shipmentStatus)) {
            return;
        }
        this.shipmentStatus = ShipmentStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
        markAsModified();
    }

    public void returnAfterIncident(final ShipmentId returnShipmentId) {
        if (ShipmentStatus.RETURN.equals(this.shipmentStatus)) {
            return;
        }
        if (!incidentReturnableStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot return shipment in current status");
        }
        ensureValidRelatedShipment(returnShipmentId);
        this.shipmentStatus = ShipmentStatus.RETURN;
        linkToReturnShipment(returnShipmentId);
    }

    public void cancelAfterIncident(final LocalDateTime currentTime) {
        if (ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            return;
        }
        ensureShipmentIsNotLost();
        if (ShipmentStatus.DELIVERY.equals(this.shipmentStatus) || ShipmentStatus.RETURN.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot cancel shipment in current status");
        }
        markAsCanceledWithoutPolicy(CancellationReason.OPERATIONAL_REASON, currentTime);
    }

    public void repack(final PackagingType packagingType, final Weight weight, final Dimensions dimensions) {
        ensureShipmentIsActive();
        ensureShipmentIsNotCanceled();
        if (packagingType != null) {
            this.packagingType = packagingType;
        }
        if (weight != null) {
            this.weight = weight;
        }
        if (dimensions != null) {
            this.dimensions = dimensions;
        }
        markAsModified();
    }

    public void markAsDelivered() {
        deliverFrom(deliverableStatuses());
    }

    public void markReturnShipmentAsDelivered() {
        deliverFrom(Stream.concat(draftStatuses().stream(), deliverableStatuses().stream()).toList());
    }

    public void notifyShipmentReturnCanceled() {
        ensurePaid();
        ensureShipmentIsNotLost();
        if (!this.shipmentStatus.equals(ShipmentStatus.RETURN) && !isLinkedToPlannedReturn()) {
            throw new ShipmentModificationException("Cannot undone return for not returned shipment");
        }
        this.shipmentStatus = ShipmentStatus.DELIVERY;
        this.shipmentType = ShipmentType.PARENT;
        this.shipmentRelatedId = null;
        this.locked = true;
        markAsModified();
    }

    public void acceptInDepartment() {
        ensurePaid();
        ensureCanBeModified();
        if (!departmentAcceptableStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be accepted in department from status "
                    + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
        markAsModified();
    }

    public boolean canBeRerouted() {
        return !Boolean.TRUE.equals(this.locked) && reroutableStatuses().contains(this.shipmentStatus);
    }

    public void reroute(final Party sender, final Party recipient) {
        ensureShipmentIsNotLost();
        if (!canBeRerouted()) {
            throw new ShipmentModificationException("Shipment cannot be rerouted from status " + shipmentStatus);
        }
        this.sender = Objects.requireNonNull(sender, "sender is required");
        this.recipient = Objects.requireNonNull(recipient, "recipient is required");
        this.shipmentStatus = ShipmentStatus.REROUTE;
        markAsModified();
    }

    public void notifyShipmentLoadedOnPallet() {
        if (ShipmentStatus.SENT.equals(this.shipmentStatus)) {
            return;
        }
        ensurePaid();
        ensureShipmentIsActive();
        if (!ShipmentStatus.CREATED.equals(this.shipmentStatus)
                && !ShipmentStatus.PREPARED.equals(this.shipmentStatus)
                && !ShipmentStatus.COLLECTED.equals(this.shipmentStatus)
                && !ShipmentStatus.ACCEPTED.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be loaded on pallet from status " + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.SENT;
        markAsModified();
    }

    public void revertLoadingFromPallet(final ShipmentWorkflowSettings shipmentWorkflowSettings) {
        ensureShipmentIsNotLost();
        if (!ShipmentStatus.SENT.equals(this.shipmentStatus)) {
            return;
        }
        this.shipmentStatus = shipmentWorkflowSettings.defaultStatus();
        markAsModified();
    }

    public void unloadFromPallet() {
        ensureShipmentIsNotLost();
        if (ShipmentStatus.ACCEPTED.equals(this.shipmentStatus)) {
            return;
        }
        ensurePaid();
        if (!ShipmentStatus.SENT.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be unloaded from pallet in status "
                    + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.ACCEPTED;
        markAsModified();
    }

    public void sendOutForDelivery() {
        ensurePaid();
        ensureShipmentIsNotLost();
        if (!ShipmentStatus.ACCEPTED.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be sent out for delivery from status "
                    + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.OUT_FOR_DELIVERY;
        markAsModified();
    }

    public void handOver() {
        if (ShipmentStatus.HANDOVER.equals(this.shipmentStatus)) {
            return;
        }
        ensurePaid();
        ensureShipmentIsNotLost();
        if (!handoverableStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be handed over from status " + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.HANDOVER;
        markAsModified();
    }

    public void notifyShipmentCollected() {
        ensurePaid();
        ensureShipmentIsNotLost();
        if (!draftStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be collected from status " + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.COLLECTED;
        markAsModified();
    }

    public void updateCountries(final ShipmentCountryRequest request) {
        ensureCanBeModified();
        this.sender = this.sender.withCountryCode(request.issuerCountry());
        this.recipient = this.recipient.withCountryCode(request.receiverCountry());
        markAsModified();
    }

    public void changeIssuerCountry(final CountryCode originCountry) {
        ensureCanBeModified();
        this.sender = this.sender.withCountryCode(originCountry);
        markAsModified();
    }

    public void changeReceiverCountry(final CountryCode destinationCountry) {
        ensureCanBeModified();
        this.recipient = this.recipient.withCountryCode(destinationCountry);
        markAsModified();
    }

    public boolean isFullyDelivered() {
        return Boolean.TRUE.equals(this.locked) && ShipmentStatus.DELIVERY.equals(this.shipmentStatus);
    }

    public boolean recipientAddressMatches(final Party recipient) {
        return Objects.equals(this.recipient.getCity(), recipient.getCity())
                && Objects.equals(this.recipient.getStreet(), recipient.getStreet())
                && Objects.equals(this.recipient.getPostalCode(), recipient.getPostalCode());
    }

    public void notifyShipmentReturnCompleted() {
        if (!ShipmentStatus.RETURN.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot complete return for not returned shipment");
        }
        this.locked = true;
        markAsModified();
    }

    public Shipment redirectToSender(final TrackingNumber trackingNumber, final ExternalId<UUID> externalShipmentId,
                                     final ShipmentWorkflowSettings shipmentWorkflowSettings) {
        ensurePaid();
        ensureShipmentIsActive();
        if (!ShipmentStatus.REDIRECT.equals(this.shipmentStatus) || this.shipmentRelatedId == null) {
            throw new ShipmentModificationException("Only redirected shipment can be redirected to sender");
        }
        return reversedShipment(this.shipmentRelatedId, trackingNumber, shipmentWorkflowSettings.defaultStatus(),
                shipmentWorkflowSettings.defaultShipmentPriority(), externalShipmentId, ShipmentType.CHILD,
                this.shipmentId);
    }

    public Shipment returnToSender(final TrackingNumber trackingNumber,
                                   final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                   final ExternalId<UUID> externalShipmentId) {
        ensureShipmentIsActive();
        if (!ShipmentStatus.RETURN.equals(this.shipmentStatus) || this.shipmentRelatedId == null) {
            throw new ShipmentModificationException("Only returned shipment can be returned to sender");
        }
        return reversedShipment(this.shipmentRelatedId, trackingNumber, shipmentWorkflowSettings.defaultStatus(),
                shipmentWorkflowSettings.defaultShipmentPriority(), externalShipmentId, ShipmentType.PARENT, null);
    }

    public Shipment prepareReturnShipmentDraft(final ShipmentId returnShipmentId, final TrackingNumber trackingNumber,
                                               final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                               final ExternalId<UUID> externalShipmentId) {
        ensureShipmentIsNotLost();
        validateReturnRequest();
        ensureValidRelatedShipment(returnShipmentId);
        final Shipment returnShipment = reversedShipment(returnShipmentId, trackingNumber, ShipmentStatus.PLANNED,
                shipmentWorkflowSettings.defaultShipmentPriority(), externalShipmentId, ShipmentType.PARENT, null);
        linkToReturnShipment(returnShipmentId);
        return returnShipment;
    }

    private void linkToReturnShipment(final ShipmentId returnShipmentId) {
        this.shipmentType = ShipmentType.CHILD;
        this.shipmentRelatedId = returnShipmentId;
        markAsModified();
    }

    private boolean isLinkedToPlannedReturn() {
        return ShipmentStatus.DELIVERY.equals(this.shipmentStatus) && ShipmentType.CHILD.equals(this.shipmentType);
    }

    private Shipment reversedShipment(final ShipmentId reversedShipmentId, final TrackingNumber trackingNumber,
                                      final ShipmentStatus shipmentStatus, final ShipmentPriority shipmentPriority,
                                      final ExternalId<UUID> externalShipmentId,
                                      final ShipmentType shipmentType, final ShipmentId shipmentRelatedId) {
        final LocalDateTime now = LocalDateTime.now();
        return new Shipment(reversedShipmentId, this.recipient, this.sender, shipmentStatus, shipmentType,
                shipmentRelatedId, this.price, now, now, false, Boolean.TRUE.equals(this.signatureRequired), shipmentPriority,
                trackingNumber, externalShipmentId, null, null, null, this.dimensions, this.weight,
                this.customerReference, this.contentDescription, this.declaredValue, this.serviceLevel,
                this.packagingType, this.source, PaymentState.NOT_REQUIRED, null, null, false, null);
    }

    public void markAsPaid() {
        if (PaymentState.PAID.equals(this.paymentState) || ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            return;
        }
        if (!PaymentState.UNPAID.equals(this.paymentState)) {
            throw new ShipmentModificationException("Shipment does not require payment");
        }
        this.paymentState = PaymentState.PAID;
        markAsModified();
    }

    public void cancelForExpiredPayment(final LocalDateTime currentTime) {
        if (ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            return;
        }
        if (!PaymentState.UNPAID.equals(this.paymentState) || !draftStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be cancelled for expired payment");
        }
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.CANCELED;
        recordCancellation(currentTime, CancellationReason.PAYMENT_EXPIRED);
        markAsModified();
    }

    public void cancel(final ShipmentWorkflowSettings config, final LocalDateTime currentTime) {
        cancel(config, currentTime, null);
    }

    public void cancel(final ShipmentWorkflowSettings config, final LocalDateTime currentTime,
                       final CancellationReason cancellationReason) {
        ensureShipmentIsNotLost();
        if (!draftStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot cancel shipment");
        }
        if (isCancellationWindowExpired(config.cancellationWindowMinutes(), currentTime)) {
            throw new ShipmentModificationException("Shipment cancellation window expired");
        }
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.CANCELED;
        recordCancellation(currentTime, cancellationReason);
        markAsModified();
    }

    public void markAsCanceledWithoutPolicy() {
        markAsCanceledWithoutPolicy(null, LocalDateTime.now());
    }

    public void markAsCanceledWithoutPolicy(final CancellationReason cancellationReason,
                                            final LocalDateTime currentTime) {
        if (ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            return;
        }
        ensureShipmentIsNotLost();
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.CANCELED;
        recordCancellation(currentTime, cancellationReason);
        markAsModified();
    }

    private void markAsModified() {
        this.updatedAt = LocalDateTime.now();
    }

    private void ensureCanBeModified() {
        ensureShipmentIsActive();
        if (Boolean.TRUE.equals(locked)) {
            throw new ShipmentModificationException(
                    "Shipment cannot be changed because it is locked");
        }
        if (ShipmentStatus.RETURN.equals(shipmentStatus)) {
            throw new ShipmentModificationException(
                    "Shipment cannot be changed after it has been sent");
        }
    }

    private void ensureValidRelatedShipment(final ShipmentId relatedShipmentId) {
        Objects.requireNonNull(relatedShipmentId, "relatedShipmentId is required");
        if (this.shipmentId.equals(relatedShipmentId)) {
            throw new ShipmentModificationException("Shipment cannot be related to itself");
        }
    }

    private void validateReturnRequest() {
        if (this.shipmentStatus != ShipmentStatus.DELIVERY) {
            throw new ShipmentModificationException("Cannot return shipment in current status");
        }
    }

    private void ensurePaid() {
        if (PaymentState.UNPAID.equals(this.paymentState)) {
            throw new ShipmentModificationException("Shipment must be paid before it leaves draft statuses");
        }
    }

    private void deliverFrom(final List<ShipmentStatus> allowedStatuses) {
        ensurePaid();
        ensureShipmentIsNotLost();
        ensureShipmentIsNotCanceled();
        ensureStatusCanChangeTo(ShipmentStatus.DELIVERY, allowedStatuses);
        this.shipmentStatus = ShipmentStatus.DELIVERY;
        this.locked = true;
        markAsModified();
    }

    private void ensureStatusCanChangeTo(final ShipmentStatus targetStatus,
                                         final List<ShipmentStatus> allowedStatuses) {
        if (!allowedStatuses.contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment status change from " + this.shipmentStatus + " to "
                    + targetStatus + " is not allowed");
        }
    }

    private void ensureShipmentIsActive() {
        ensureShipmentIsNotDelivered();
        ensureShipmentIsNotLost();
    }

    private void ensureShipmentIsNotLost() {
        if (ShipmentStatus.LOST.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Lost shipment is read-only");
        }
    }

    private void ensureShipmentIsNotCanceled() {
        if (ShipmentStatus.CANCELED.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Canceled shipment is read-only");
        }
    }

    private void ensureShipmentIsNotDelivered() {
        if (ShipmentStatus.DELIVERY.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Delivered shipment cannot be changed");
        }
    }

    private void recordCancellation(final LocalDateTime currentTime,
                                    final CancellationReason cancellationReason) {
        this.cancelledAt = Objects.requireNonNull(currentTime, "currentTime is required");
        this.cancellationReason = cancellationReason;
    }

    private boolean isCancellationWindowExpired(final int cancellationWindowMinutes, final LocalDateTime currentTime) {
        if (cancellationWindowMinutes <= 0) {
            return true;
        }

        return currentTime.isAfter(this.createdAt.plusMinutes(cancellationWindowMinutes));
    }

    private List<ShipmentStatus> incidentReturnableStatuses() {
        return List.of(ShipmentStatus.COLLECTED, ShipmentStatus.ACCEPTED, ShipmentStatus.SENT,
                ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.HANDOVER, ShipmentStatus.UNDELIVERABLE,
                ShipmentStatus.DELIVERY);
    }

    private List<ShipmentStatus> handoverableStatuses() {
        return List.of(ShipmentStatus.SENT, ShipmentStatus.COLLECTED, ShipmentStatus.ACCEPTED,
                ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.REROUTE, ShipmentStatus.REDIRECT);
    }

    private List<ShipmentStatus> inTransitStatuses() {
        return List.of(ShipmentStatus.COLLECTED, ShipmentStatus.ACCEPTED, ShipmentStatus.SENT,
                ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.HANDOVER, ShipmentStatus.UNDELIVERABLE,
                ShipmentStatus.REROUTE);
    }

    private List<ShipmentStatus> deliverableStatuses() {
        return Stream.concat(inTransitStatuses().stream(), Stream.of(ShipmentStatus.REDIRECT)).toList();
    }

    private List<ShipmentStatus> sendableStatuses() {
        return List.of(ShipmentStatus.CREATED, ShipmentStatus.PREPARED, ShipmentStatus.COLLECTED,
                ShipmentStatus.ACCEPTED, ShipmentStatus.SENT, ShipmentStatus.OUT_FOR_DELIVERY);
    }

    private List<ShipmentStatus> draftStatuses() {
        return List.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED);
    }

    private List<ShipmentStatus> departmentAcceptableStatuses() {
        return List.of(ShipmentStatus.CREATED, ShipmentStatus.PREPARED, ShipmentStatus.COLLECTED, ShipmentStatus.SENT,
                ShipmentStatus.REROUTE, ShipmentStatus.OUT_FOR_DELIVERY);
    }

    private List<ShipmentStatus> reroutableStatuses() {
        return List.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED, ShipmentStatus.REROUTE);
    }
}
