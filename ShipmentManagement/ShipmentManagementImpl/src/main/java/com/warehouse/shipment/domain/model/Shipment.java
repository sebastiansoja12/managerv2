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


public class Shipment {

    private ShipmentId shipmentId;

    private Party sender;

    private Party recipient;

    private ShipmentStatus shipmentStatus;

    private ShipmentType shipmentType;

    private ShipmentId shipmentRelatedId;

    private Money price;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime acceptedAt;

    private LocalDateTime cancelledAt;

    private CancellationReason cancellationReason;

    private Boolean locked;

    private Boolean signatureRequired;

    private ShipmentPriority shipmentPriority;

    private ShipmentServiceLevel serviceLevel;

    private PackagingType packagingType;

    private TrackingNumber trackingNumber;

    private ExternalId<UUID> externalShipmentId;

    private Dimensions dimensions;

    private Weight weight;

    private CustomerReference customerReference;

    private String contentDescription;

    private Money declaredValue;

    private ShipmentSource source;

    private PaymentState paymentState;

    private PriceQuoteId priceQuoteId;

    private BillingCustomerId billingCustomerId;

    private Long version;

    private Shipment(final ShipmentId shipmentId,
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
                    final ExternalId<UUID> externalShipmentId) {
        this.shipmentId = shipmentId;
		this.sender = sender;
		this.recipient = recipient;
		this.shipmentStatus = shipmentStatus;
		this.shipmentRelatedId = shipmentRelatedId;
		this.shipmentType = shipmentType;
		this.price = price;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.locked = locked;
        this.signatureRequired = signatureRequired;
        this.shipmentPriority = shipmentPriority;
        this.serviceLevel = ShipmentServiceLevel.STANDARD;
        this.trackingNumber = trackingNumber;
        this.externalShipmentId = externalShipmentId;
        this.source = ShipmentSource.WEB;
    }

    public Shipment(final ShipmentId shipmentId,
                    final Party sender,
                    final Party recipient,
                    final ShipmentId shipmentRelatedId,
                    final Money price,
                    final Boolean locked,
                    final ShipmentPriority shipmentPriority,
                    final TrackingNumber trackingNumber,
                    final ShipmentStatus status) {
        this.shipmentId = shipmentId;
        this.sender = sender;
        this.recipient = recipient;
        this.shipmentStatus = status;
        this.shipmentRelatedId = shipmentRelatedId;
        this.shipmentType = shipmentRelatedId != null ? ShipmentType.CHILD : ShipmentType.PARENT;
        this.price = price;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.locked = locked;
        this.signatureRequired = false;
        this.shipmentPriority = shipmentPriority;
        this.serviceLevel = ShipmentServiceLevel.STANDARD;
        this.trackingNumber = trackingNumber;
        this.externalShipmentId = ExternalId.randomUUID();
        this.source = ShipmentSource.WEB;
        this.paymentState = PaymentState.NOT_REQUIRED;
    }

    public Shipment(final ShipmentId shipmentId,
                    final Party sender,
                    final Party recipient,
                    final ShipmentId shipmentRelatedId,
                    final Money price,
                    final Boolean locked,
                    final ShipmentPriority shipmentPriority,
                    final TrackingNumber trackingNumber,
                    final ShipmentStatus status,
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
                    final BillingCustomerId billingCustomerId) {
        this.shipmentId = shipmentId;
        this.sender = sender;
        this.recipient = recipient;
        this.shipmentStatus = status;
        this.shipmentRelatedId = shipmentRelatedId;
        this.shipmentType = shipmentRelatedId != null ? ShipmentType.CHILD : ShipmentType.PARENT;
        this.price = price;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.locked = locked;
        this.signatureRequired = false;
        this.shipmentPriority = shipmentPriority;
        this.serviceLevel = serviceLevel == null ? ShipmentServiceLevel.STANDARD : serviceLevel;
        this.packagingType = packagingType;
        this.trackingNumber = trackingNumber;
        this.externalShipmentId = ExternalId.randomUUID();
        this.dimensions = dimensions;
        this.weight = weight;
        this.customerReference = customerReference;
        this.contentDescription = contentDescription;
        this.declaredValue = declaredValue;
        this.source = source;
        this.paymentState = paymentState;
        this.priceQuoteId = priceQuoteId;
        this.billingCustomerId = billingCustomerId;
    }

    public static Shipment parentShipment(final ShipmentId shipmentId,
                                          final Party sender,
                                          final Party recipient,
                                          final ShipmentId shipmentRelatedId,
                                          final Money price,
                                          final boolean signatureRequired,
                                          final ShipmentPriority shipmentPriority,
                                          final TrackingNumber trackingNumber,
                                          final ShipmentStatus status) {
        final Shipment shipment = new Shipment(shipmentId, sender, recipient, shipmentRelatedId,
                price, false, shipmentPriority, trackingNumber, status);
		shipment.signatureRequired = signatureRequired;
		return shipment;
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
                                     final Long version) {
        final Shipment shipment = new Shipment(shipmentId, sender, recipient, shipmentStatus, shipmentType,
                shipmentRelatedId, price, createdAt, updatedAt, locked, signatureRequired,
                shipmentPriority, trackingNumber, externalShipmentId);
        shipment.acceptedAt = acceptedAt;
        shipment.cancelledAt = cancelledAt;
        shipment.cancellationReason = cancellationReason;
        shipment.dimensions = dimensions;
        shipment.weight = weight;
        shipment.customerReference = customerReference;
        shipment.contentDescription = contentDescription;
        shipment.declaredValue = declaredValue;
        shipment.serviceLevel = serviceLevel == null ? ShipmentServiceLevel.STANDARD : serviceLevel;
        shipment.packagingType = packagingType;
        shipment.source = source;
        shipment.paymentState = paymentState;
        shipment.priceQuoteId = priceQuoteId;
        shipment.billingCustomerId = billingCustomerId;
        shipment.version = version;
        return shipment;
    }

	public ShipmentSnapshot snapshot() {
		return new ShipmentSnapshot(shipmentId, sender, recipient,
				shipmentStatus, shipmentType, shipmentRelatedId, price, createdAt, updatedAt, locked, signatureRequired,
				shipmentPriority, trackingNumber, externalShipmentId, acceptedAt, cancelledAt, cancellationReason, dimensions, weight, customerReference,
				contentDescription, declaredValue, serviceLevel, packagingType, source, paymentState, priceQuoteId,
				billingCustomerId);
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

    public void applyPersistedVersion(final Long persistedVersion) {
        this.version = persistedVersion;
    }

    public void prepareShipmentToCreate() {
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.CREATED;
        this.createdAt = LocalDateTime.now();
    }

    public void prepareShipmentToReroute() {
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.REROUTE;
        markAsModified();
    }

    public void prepareShipmentToRedirect(final ShipmentId newRelatedShipmentId) {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.REDIRECT;
        this.shipmentType = ShipmentType.CHILD;
        this.shipmentRelatedId = newRelatedShipmentId;
        markAsModified();
        lockShipment();
    }

    public void lockShipment() {
        ensureShipmentIsNotLost();
        this.locked = true;
        markAsModified();
    }

    public void prepareShipmentToSend() {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.SENT;
        markAsModified();
    }

    public void prepareShipmentToDeliver() {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.DELIVERY;
        markAsModified();
    }

    public void changeSender(final Party sender) {
        ensureCanBeModified();
        this.sender = sender;
        markAsModified();
    }

    public void changeRecipient(final Party recipient) {
        ensureCanBeModified();
        this.recipient = recipient;
        markAsModified();
    }

    public void changePrice(final Money price) {
        ensureCanBeModified();
        this.price = price;
        markAsModified();
    }

    public void markAsModified() {
        this.updatedAt = LocalDateTime.now();
    }

    public void update(final ShipmentUpdate shipmentUpdate) {
        ensureCanBeModified();
        this.recipient = shipmentUpdate.getRecipient();
        this.sender = shipmentUpdate.getSender();
        markAsModified();
    }

    public void update(final Party sender, final Party recipient, final ShipmentStatus shipmentStatus,
                       final ShipmentPriority shipmentPriority, final Money price,
                       final Boolean signatureRequired, final Dimensions dimensions, final Weight weight,
                       final CustomerReference customerReference, final String contentDescription,
                       final Money declaredValue) {
        update(sender, recipient, shipmentStatus, shipmentPriority, price,
                signatureRequired, dimensions, weight, customerReference,
                contentDescription, declaredValue, null, null);
    }

    public void update(final Party sender, final Party recipient, final ShipmentStatus shipmentStatus,
                       final ShipmentPriority shipmentPriority,
                       final Money price,
                       final Boolean signatureRequired,
                       final Dimensions dimensions, final Weight weight,
                       final CustomerReference customerReference, final String contentDescription,
                       final Money declaredValue, final ShipmentServiceLevel serviceLevel,
                       final PackagingType packagingType) {
        ensurePaidFor(shipmentStatus);
        ensureCanBeModified();
        this.recipient = recipient;
        this.sender = sender;
        this.shipmentStatus = shipmentStatus;
        this.shipmentPriority = shipmentPriority;
        this.price = price;
        this.signatureRequired = signatureRequired;
        this.dimensions = dimensions;
        this.weight = weight;
        this.customerReference = customerReference;
        this.contentDescription = contentDescription;
        this.declaredValue = declaredValue;
        this.serviceLevel = serviceLevel == null ? this.serviceLevel : serviceLevel;
        this.packagingType = packagingType == null ? this.packagingType : packagingType;
        markAsModified();
    }

    public void changeShipmentType(final ShipmentType shipmentType) {
        ensureShipmentIsActive();
        this.shipmentType = shipmentType;
        this.shipmentRelatedId = null;
        this.locked = false;
        markAsModified();
    }

    public void changeShipmentStatus(final ShipmentStatus shipmentStatus) {
        ensurePaidFor(shipmentStatus);
        ensureCanBeModified();
        this.shipmentStatus = shipmentStatus;
        markAsModified();
    }

    public void notifyRelatedShipmentRedirected(final ShipmentId relatedShipmentId) {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentRelatedId = relatedShipmentId;
        this.shipmentType = ShipmentType.CHILD;
        this.shipmentStatus = ShipmentStatus.REDIRECT;
        lockShipment();
        markAsModified();
    }

    public void changeSignatureRequired(final boolean signatureRequired) {
        ensureCanBeModified();
        this.signatureRequired = signatureRequired;
        markAsModified();
    }

    private void ensureCanBeModified() {
        ensureShipmentIsActive();
        if (Boolean.TRUE.equals(locked)) {
            throw new ShipmentModificationException(
                    "Shipment cannot be changed because it is locked");
        }
        if (ShipmentStatus.DELIVERY.equals(shipmentStatus)
                || ShipmentStatus.RETURN.equals(shipmentStatus)) {
            throw new ShipmentModificationException(
                    "Shipment cannot be changed after it has been sent");
        }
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

    public void changeShipmentRelatedId(final ShipmentId relatedShipmentId) {
        ensureShipmentIsActive();
        this.shipmentRelatedId = relatedShipmentId;
        markAsModified();
    }

    public void notifyRelatedShipmentLocked() {
        ensureShipmentIsActive();
        this.shipmentType = ShipmentType.PARENT;
        this.shipmentRelatedId = null;
        unlockShipment();
        markAsModified();
    }

    public void notifyShipmentRerouted() {
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.REROUTE;
        markAsModified();
    }

    public void notifyShipmentSent() {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentStatus = ShipmentStatus.SENT;
        markAsModified();
    }

    private void validateReturnRequest() {
        if (this.shipmentStatus != ShipmentStatus.DELIVERY
                && this.shipmentStatus != ShipmentStatus.UNDELIVERABLE) {
            throw new ShipmentModificationException("Cannot return shipment in current status");
        }
    }

    public void notifyShipmentReturned() {
        validateReturnRequest();
        this.shipmentStatus = ShipmentStatus.RETURN;
        markAsModified();
    }

    public void notifyShipmentReturned(final ShipmentId shipmentRelatedId) {
        validateReturnRequest();
        this.shipmentStatus = ShipmentStatus.RETURN;
        this.shipmentRelatedId = shipmentRelatedId;
        markAsModified();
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

    public void returnAfterIncident(final ShipmentId returnShipmentId) {
        if (ShipmentStatus.RETURN.equals(this.shipmentStatus)) {
            return;
        }
        if (!incidentReturnableStatuses().contains(this.shipmentStatus)) {
            throw new ShipmentModificationException("Cannot return shipment in current status");
        }
        this.shipmentStatus = ShipmentStatus.RETURN;
        this.shipmentRelatedId = returnShipmentId;
        markAsModified();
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
        ensurePaid();
        ensureShipmentIsNotLost();
        this.shipmentStatus = ShipmentStatus.DELIVERY;
        this.locked = true;
        markAsModified();
    }

    public void notifyShipmentReturnCanceled() {
        ensurePaid();
        ensureShipmentIsNotLost();
        if (!this.shipmentStatus.equals(ShipmentStatus.RETURN)) {
            throw new ShipmentModificationException("Cannot undone return for not returned shipment");
        }
        this.shipmentStatus = ShipmentStatus.DELIVERY;
        this.shipmentRelatedId = null;
        this.locked = true;
        markAsModified();
    }

    public void notifyShipmentAccepted() {
        ensurePaid();
        ensureCanBeModified();
        if (!ShipmentStatus.SENT.equals(this.shipmentStatus)
                && !ShipmentStatus.COLLECTED.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Shipment cannot be accepted from status " + shipmentStatus);
        }
        this.shipmentStatus = ShipmentStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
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
        this.sender = sender;
        this.recipient = recipient;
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

    private void unlockShipment() {
        this.locked = false;
    }

    public boolean validateShipmentPrice() {
        return this.price == null;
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

    public void changeShipmentTypeWithRelatedId(final ShipmentType shipmentType, final ShipmentId relatedShipmentId) {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentType = shipmentType;
        this.shipmentRelatedId = relatedShipmentId;
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.REDIRECT;
        markAsModified();
    }

    public void lockShipmentWithShipmentType(final ShipmentType shipmentType) {
        ensureShipmentIsActive();
        this.shipmentType = shipmentType;
        lockShipment();
    }

    public boolean isFullyDelivered() {
        return isLocked() && ShipmentStatus.DELIVERY.equals(this.shipmentStatus);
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

    public Shipment redirectToSender(final ShipmentId shipmentId, final TrackingNumber trackingNumber,
                                     final ExternalId<UUID> externalShipmentId, final ShipmentWorkflowSettings shipmentWorkflowSettings) {
        ensurePaid();
        ensureShipmentIsActive();
        this.shipmentId = shipmentId;
        this.shipmentType = ShipmentType.PARENT;

        final Party newSender = new Party(
                recipient.getFirstName(),
                recipient.getLastName(),
                recipient.getEmail(),
                recipient.getTelephoneNumber(),
                recipient.getCity(),
                recipient.getPostalCode(),
                recipient.getStreet(),
                recipient.getCountryCode()
        );

        final Party newRecipient = new Party(
                sender.getFirstName(),
                sender.getLastName(),
                sender.getEmail(),
                sender.getTelephoneNumber(),
                sender.getCity(),
                sender.getPostalCode(),
                sender.getStreet(),
                sender.getCountryCode()
        );

        this.sender = newSender;
        this.recipient = newRecipient;

        this.shipmentStatus = shipmentWorkflowSettings.defaultStatus();
        this.shipmentPriority = shipmentWorkflowSettings.defaultShipmentPriority();
        this.externalShipmentId = externalShipmentId;
        this.trackingNumber = trackingNumber;
        this.shipmentRelatedId = null;
        clearPayment();

        markAsModified();

        return this;
    }

    public Shipment returnToSender(final ShipmentId shipmentId, final TrackingNumber trackingNumber,
                                   final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                   final ExternalId<UUID> externalShipmentId) {
        ensureShipmentIsActive();
        becomeReturnShipment(shipmentId, trackingNumber, shipmentWorkflowSettings.defaultStatus(),
                shipmentWorkflowSettings.defaultShipmentPriority(), externalShipmentId);
        return this;
    }

    public Shipment prepareReturnShipmentDraft(final ShipmentId shipmentId, final TrackingNumber trackingNumber,
                                               final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                               final ExternalId<UUID> externalShipmentId) {
        ensureShipmentIsNotLost();
        validateReturnRequest();
        becomeReturnShipment(shipmentId, trackingNumber, ShipmentStatus.PLANNED,
                shipmentWorkflowSettings.defaultShipmentPriority(), externalShipmentId);
        return this;
    }

    private void becomeReturnShipment(final ShipmentId shipmentId, final TrackingNumber trackingNumber,
                                      final ShipmentStatus shipmentStatus, final ShipmentPriority shipmentPriority,
                                      final ExternalId<UUID> externalShipmentId) {
        this.shipmentId = shipmentId;
        this.shipmentType = ShipmentType.PARENT;

        final Party newSender = new Party(
                recipient.getFirstName(),
                recipient.getLastName(),
                recipient.getEmail(),
                recipient.getTelephoneNumber(),
                recipient.getCity(),
                recipient.getPostalCode(),
                recipient.getStreet(),
                recipient.getCountryCode()
        );

        final Party newRecipient = new Party(
                sender.getFirstName(),
                sender.getLastName(),
                sender.getEmail(),
                sender.getTelephoneNumber(),
                sender.getCity(),
                sender.getPostalCode(),
                sender.getStreet(),
                sender.getCountryCode()
        );

        this.sender = newSender;
        this.recipient = newRecipient;

        this.shipmentStatus = shipmentStatus;
        this.shipmentPriority = shipmentPriority;
        this.externalShipmentId = externalShipmentId;
        this.trackingNumber = trackingNumber;
        this.shipmentRelatedId = null;
        this.locked = false;
        this.createdAt = LocalDateTime.now();
        this.acceptedAt = null;
        clearPayment();

        markAsModified();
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

    private void ensurePaid() {
        if (PaymentState.UNPAID.equals(this.paymentState)) {
            throw new ShipmentModificationException("Shipment must be paid before it leaves draft statuses");
        }
    }

    private void ensurePaidFor(final ShipmentStatus targetStatus) {
        if (paymentRequiredStatuses().contains(targetStatus)) {
            ensurePaid();
        }
    }

    private void clearPayment() {
        this.paymentState = PaymentState.NOT_REQUIRED;
        this.priceQuoteId = null;
        this.billingCustomerId = null;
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

    private void ensureShipmentIsNotDelivered() {
        if (ShipmentStatus.DELIVERY.equals(this.shipmentStatus)) {
            throw new ShipmentModificationException("Delivered shipment cannot be changed");
        }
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
        ensureShipmentIsNotLost();
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.CANCELED;
        recordCancellation(LocalDateTime.now(), null);
        markAsModified();
    }

    public void markAsCanceledWithoutPolicy(final CancellationReason cancellationReason,
                                            final LocalDateTime currentTime) {
        ensureShipmentIsNotLost();
        this.locked = true;
        this.shipmentStatus = ShipmentStatus.CANCELED;
        recordCancellation(currentTime, cancellationReason);
        markAsModified();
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

    private List<ShipmentStatus> draftStatuses() {
        return List.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED);
    }

    private List<ShipmentStatus> paymentRequiredStatuses() {
        return List.of(ShipmentStatus.COLLECTED, ShipmentStatus.ACCEPTED, ShipmentStatus.SENT,
                ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.HANDOVER, ShipmentStatus.DELIVERY);
    }

    private List<ShipmentStatus> departmentAcceptableStatuses() {
        return List.of(ShipmentStatus.CREATED, ShipmentStatus.PREPARED, ShipmentStatus.COLLECTED, ShipmentStatus.SENT);
    }

    private List<ShipmentStatus> reroutableStatuses() {
        return List.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED, ShipmentStatus.REROUTE);
    }
}
