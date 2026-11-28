package com.warehouse.shipment.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.CancellationReason;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import jakarta.persistence.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;

@Table(name = "shipment_rd")
@Entity(name = "shipment.ShipmentReadEntity")
public class ShipmentReadEntity extends BelongsToOperator {

    @Column(name = "shipment_id")
    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @Valid
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "firstName", column = @Column(name = "first_name", nullable = false)),
            @AttributeOverride(name = "lastName", column = @Column(name = "last_name", nullable = false)),
            @AttributeOverride(name = "email", column = @Column(name = "sender_email", nullable = false)),
            @AttributeOverride(name = "telephoneNumber", column = @Column(name = "sender_telephone", nullable = false)),
            @AttributeOverride(name = "city", column = @Column(name = "sender_city", nullable = false)),
            @AttributeOverride(name = "street", column = @Column(name = "sender_street", nullable = false)),
            @AttributeOverride(name = "postalCode", column = @Column(name = "sender_postal_code", nullable = false)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "sender_country_code"))
    })
    private PartyEntity sender;

    @Valid
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "firstName", column = @Column(name = "recipient_first_name", nullable = false)),
            @AttributeOverride(name = "lastName", column = @Column(name = "recipient_last_name", nullable = false)),
            @AttributeOverride(name = "email", column = @Column(name = "recipient_email", nullable = false)),
            @AttributeOverride(name = "telephoneNumber", column = @Column(name = "recipient_telephone", nullable = false)),
            @AttributeOverride(name = "city", column = @Column(name = "recipient_city", nullable = false)),
            @AttributeOverride(name = "street", column = @Column(name = "recipient_street", nullable = false)),
            @AttributeOverride(name = "postalCode", column = @Column(name = "recipient_postal_code", nullable = false)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "recipient_country_code"))
    })
    private PartyEntity recipient;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ShipmentStatus shipmentStatus;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ShipmentType shipmentType;

    @Column(name = "shipment_related_id")
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_related_id"))
    private ShipmentId shipmentRelatedId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Embedded
    private DimensionsEntity dimensions;

    @Embedded
    private WeightEntity weight;

    @Column(name = "customer_reference")
    private String customerReference;

    @Column(name = "content_description", length = 1000)
    private String contentDescription;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "declared_value_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "declared_value_currency"))
    })
    private Money declaredValue;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason")
    @Enumerated(EnumType.STRING)
    private CancellationReason cancellationReason;

    @Column(name = "locked", nullable = false)
    private Boolean locked;

    @Column(name = "shipment_priority", nullable = false)
    @Enumerated(EnumType.STRING)
    private ShipmentPriority shipmentPriority;

    @Column(name = "service_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private ShipmentServiceLevel serviceLevel;

    @Column(name = "packaging_type")
    @Enumerated(EnumType.STRING)
    private PackagingType packagingType;

    @Column(name = "source", nullable = false)
    @Enumerated(EnumType.STRING)
    private ShipmentSource source;

    @Column(name = "payment_state", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentState paymentState;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "price_quote_id"))
    private PriceQuoteId priceQuoteId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "billing_customer_id"))
    private BillingCustomerId billingCustomerId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "price_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency"))
    })
    private Money price;

    @Column(name = "signature_required", nullable = false)
    private Boolean signatureRequired;

    @Column(name = "external_id", nullable = false)
    @AttributeOverride(name = "value", column = @Column(name = "external_id"))
    private ExternalId<String> externalId;

    @Column(name = "tracking_number", nullable = false)
    @AttributeOverride(name = "value", column = @Column(name = "tracking_number"))
    private TrackingNumber trackingNumber;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "origin_department_id"))
    private DepartmentId originDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "destination_department_id"))
    private DepartmentId destinationDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "current_department_id"))
    private DepartmentId currentDepartmentId;

    @Column(name = "planned_delivery_at")
    private LocalDateTime plannedDeliveryAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "courier_code")
    private String courierCode;

    @Column(name = "courier_name")
    private String courierName;

    @Column(name = "incident_reported", nullable = false)
    private Boolean incidentReported;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "pallet_tracking_number"))
    private PalletTrackingNumber palletTrackingNumber;

    public ShipmentReadEntity() {
    }

    public ShipmentReadEntity(final ShipmentId shipmentId,
                              final PartyEntity sender,
                              final PartyEntity recipient,
                              final ShipmentStatus shipmentStatus,
                              final ShipmentType shipmentType,
                              final ShipmentId shipmentRelatedId,
                              final LocalDateTime createdAt,
                              final LocalDateTime updatedAt,
                              final DimensionsEntity dimensions,
                              final WeightEntity weight,
                              final String customerReference,
                              final String contentDescription,
                              final Money declaredValue,
                              final LocalDateTime acceptedAt,
                              final LocalDateTime cancelledAt,
                              final CancellationReason cancellationReason,
                              final Boolean locked,
                              final ShipmentPriority shipmentPriority,
                              final ShipmentServiceLevel serviceLevel,
                              final PackagingType packagingType,
                              final ShipmentSource source,
                              final PaymentState paymentState,
                              final PriceQuoteId priceQuoteId,
                              final BillingCustomerId billingCustomerId,
                              final Money price,
                              final Boolean signatureRequired,
                              final ExternalId<String> externalId,
                              final TrackingNumber trackingNumber,
                              final DepartmentId originDepartmentId,
                              final DepartmentId destinationDepartmentId,
                              final DepartmentId currentDepartmentId,
                              final LocalDateTime plannedDeliveryAt,
                              final LocalDateTime deliveredAt,
                              final String courierCode,
                              final String courierName,
                              final Boolean incidentReported,
                              final PalletTrackingNumber palletTrackingNumber) {
        this.shipmentId = shipmentId;
        this.sender = sender;
        this.recipient = recipient;
        this.shipmentStatus = shipmentStatus;
        this.shipmentType = shipmentType;
        this.shipmentRelatedId = shipmentRelatedId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.dimensions = dimensions;
        this.weight = weight;
        this.customerReference = customerReference;
        this.contentDescription = contentDescription;
        this.declaredValue = declaredValue;
        this.acceptedAt = acceptedAt;
        this.cancelledAt = cancelledAt;
        this.cancellationReason = cancellationReason;
        this.locked = locked;
        this.shipmentPriority = shipmentPriority;
        this.serviceLevel = serviceLevel;
        this.packagingType = packagingType;
        this.source = source;
        this.paymentState = paymentState;
        this.priceQuoteId = priceQuoteId;
        this.billingCustomerId = billingCustomerId;
        this.price = price;
        this.signatureRequired = signatureRequired;
        this.externalId = externalId;
        this.trackingNumber = trackingNumber;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = currentDepartmentId;
        this.plannedDeliveryAt = plannedDeliveryAt;
        this.deliveredAt = deliveredAt;
        this.courierCode = courierCode;
        this.courierName = courierName;
        this.incidentReported = incidentReported;
        this.palletTrackingNumber = palletTrackingNumber;
    }

    public static ShipmentReadEntityBuilder builder() {
        return new ShipmentReadEntityBuilder();
    }

    public ShipmentReadEntityBuilder toBuilder() {
        return new ShipmentReadEntityBuilder()
                .shipmentId(this.shipmentId)
                .sender(this.sender)
                .recipient(this.recipient)
                .shipmentStatus(this.shipmentStatus)
                .shipmentType(this.shipmentType)
                .shipmentRelatedId(this.shipmentRelatedId)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .dimensions(this.dimensions)
                .weight(this.weight)
                .customerReference(this.customerReference)
                .contentDescription(this.contentDescription)
                .declaredValue(this.declaredValue)
                .acceptedAt(this.acceptedAt)
                .cancelledAt(this.cancelledAt)
                .cancellationReason(this.cancellationReason)
                .locked(this.locked)
                .shipmentPriority(this.shipmentPriority)
                .serviceLevel(this.serviceLevel)
                .packagingType(this.packagingType)
                .source(this.source)
                .paymentState(this.paymentState)
                .priceQuoteId(this.priceQuoteId)
                .billingCustomerId(this.billingCustomerId)
                .price(this.price)
                .signatureRequired(this.signatureRequired)
                .externalId(this.externalId)
                .trackingNumber(this.trackingNumber)
                .originDepartmentId(this.originDepartmentId)
                .destinationDepartmentId(this.destinationDepartmentId)
                .currentDepartmentId(this.currentDepartmentId)
                .plannedDeliveryAt(this.plannedDeliveryAt)
                .deliveredAt(this.deliveredAt)
                .courierCode(this.courierCode)
                .courierName(this.courierName)
                .incidentReported(this.incidentReported)
                .palletTrackingNumber(this.palletTrackingNumber);
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public PartyEntity getSender() {
        return sender;
    }

    public PartyEntity getRecipient() {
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

    public DimensionsEntity getDimensions() {
        return dimensions;
    }

    public WeightEntity getWeight() {
        return weight;
    }

    public String getCustomerReference() {
        return customerReference;
    }

    public String getContentDescription() {
        return contentDescription;
    }

    public Money getDeclaredValue() {
        return declaredValue;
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

    public Boolean getLocked() {
        return locked;
    }

    public ShipmentPriority getShipmentPriority() {
        return shipmentPriority;
    }

    public ShipmentServiceLevel getServiceLevel() {
        return serviceLevel;
    }

    public PackagingType getPackagingType() {
        return packagingType;
    }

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

    public Money getPrice() {
        return price;
    }

    public Boolean getSignatureRequired() {
        return signatureRequired;
    }

    public ExternalId<String> getExternalId() {
        return externalId;
    }

    public TrackingNumber getTrackingNumber() {
        return trackingNumber;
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

    public LocalDateTime getPlannedDeliveryAt() {
        return plannedDeliveryAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public String getCourierCode() {
        return courierCode;
    }

    public String getCourierName() {
        return courierName;
    }

    public Boolean getIncidentReported() {
        return incidentReported;
    }

    public PalletTrackingNumber getPalletTrackingNumber() {
        return palletTrackingNumber;
    }

    public static class ShipmentReadEntityBuilder {

        private ShipmentId shipmentId;
        private PartyEntity sender;
        private PartyEntity recipient;
        private ShipmentStatus shipmentStatus;
        private ShipmentType shipmentType;
        private ShipmentId shipmentRelatedId;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private DimensionsEntity dimensions;
        private WeightEntity weight;
        private String customerReference;
        private String contentDescription;
        private Money declaredValue;
        private LocalDateTime acceptedAt;
        private LocalDateTime cancelledAt;
        private CancellationReason cancellationReason;
        private Boolean locked;
        private ShipmentPriority shipmentPriority;
        private ShipmentServiceLevel serviceLevel;
        private PackagingType packagingType;
        private ShipmentSource source;
        private PaymentState paymentState;
        private PriceQuoteId priceQuoteId;
        private BillingCustomerId billingCustomerId;
        private Money price;
        private Boolean signatureRequired;
        private ExternalId<String> externalId;
        private TrackingNumber trackingNumber;
        private DepartmentId originDepartmentId;
        private DepartmentId destinationDepartmentId;
        private DepartmentId currentDepartmentId;
        private LocalDateTime plannedDeliveryAt;
        private LocalDateTime deliveredAt;
        private String courierCode;
        private String courierName;
        private Boolean incidentReported;
        private PalletTrackingNumber palletTrackingNumber;

        ShipmentReadEntityBuilder() {
        }

        public ShipmentReadEntityBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ShipmentReadEntityBuilder sender(final PartyEntity sender) {
            this.sender = sender;
            return this;
        }

        public ShipmentReadEntityBuilder recipient(final PartyEntity recipient) {
            this.recipient = recipient;
            return this;
        }

        public ShipmentReadEntityBuilder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public ShipmentReadEntityBuilder shipmentType(final ShipmentType shipmentType) {
            this.shipmentType = shipmentType;
            return this;
        }

        public ShipmentReadEntityBuilder shipmentRelatedId(final ShipmentId shipmentRelatedId) {
            this.shipmentRelatedId = shipmentRelatedId;
            return this;
        }

        public ShipmentReadEntityBuilder createdAt(final LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ShipmentReadEntityBuilder updatedAt(final LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public ShipmentReadEntityBuilder dimensions(final DimensionsEntity dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public ShipmentReadEntityBuilder weight(final WeightEntity weight) {
            this.weight = weight;
            return this;
        }

        public ShipmentReadEntityBuilder customerReference(final String customerReference) {
            this.customerReference = customerReference;
            return this;
        }

        public ShipmentReadEntityBuilder contentDescription(final String contentDescription) {
            this.contentDescription = contentDescription;
            return this;
        }

        public ShipmentReadEntityBuilder declaredValue(final Money declaredValue) {
            this.declaredValue = declaredValue;
            return this;
        }

        public ShipmentReadEntityBuilder acceptedAt(final LocalDateTime acceptedAt) {
            this.acceptedAt = acceptedAt;
            return this;
        }

        public ShipmentReadEntityBuilder cancelledAt(final LocalDateTime cancelledAt) {
            this.cancelledAt = cancelledAt;
            return this;
        }

        public ShipmentReadEntityBuilder cancellationReason(final CancellationReason cancellationReason) {
            this.cancellationReason = cancellationReason;
            return this;
        }

        public ShipmentReadEntityBuilder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public ShipmentReadEntityBuilder shipmentPriority(final ShipmentPriority shipmentPriority) {
            this.shipmentPriority = shipmentPriority;
            return this;
        }

        public ShipmentReadEntityBuilder serviceLevel(final ShipmentServiceLevel serviceLevel) {
            this.serviceLevel = serviceLevel;
            return this;
        }

        public ShipmentReadEntityBuilder packagingType(final PackagingType packagingType) {
            this.packagingType = packagingType;
            return this;
        }

        public ShipmentReadEntityBuilder source(final ShipmentSource source) {
            this.source = source;
            return this;
        }

        public ShipmentReadEntityBuilder paymentState(final PaymentState paymentState) {
            this.paymentState = paymentState;
            return this;
        }

        public ShipmentReadEntityBuilder priceQuoteId(final PriceQuoteId priceQuoteId) {
            this.priceQuoteId = priceQuoteId;
            return this;
        }

        public ShipmentReadEntityBuilder billingCustomerId(final BillingCustomerId billingCustomerId) {
            this.billingCustomerId = billingCustomerId;
            return this;
        }

        public ShipmentReadEntityBuilder price(final Money price) {
            this.price = price;
            return this;
        }

        public ShipmentReadEntityBuilder signatureRequired(final Boolean signatureRequired) {
            this.signatureRequired = signatureRequired;
            return this;
        }

        public ShipmentReadEntityBuilder externalId(final ExternalId<String> externalId) {
            this.externalId = externalId;
            return this;
        }

        public ShipmentReadEntityBuilder trackingNumber(final TrackingNumber trackingNumber) {
            this.trackingNumber = trackingNumber;
            return this;
        }

        public ShipmentReadEntityBuilder originDepartmentId(final DepartmentId originDepartmentId) {
            this.originDepartmentId = originDepartmentId;
            return this;
        }

        public ShipmentReadEntityBuilder destinationDepartmentId(final DepartmentId destinationDepartmentId) {
            this.destinationDepartmentId = destinationDepartmentId;
            return this;
        }

        public ShipmentReadEntityBuilder currentDepartmentId(final DepartmentId currentDepartmentId) {
            this.currentDepartmentId = currentDepartmentId;
            return this;
        }

        public ShipmentReadEntityBuilder plannedDeliveryAt(final LocalDateTime plannedDeliveryAt) {
            this.plannedDeliveryAt = plannedDeliveryAt;
            return this;
        }

        public ShipmentReadEntityBuilder deliveredAt(final LocalDateTime deliveredAt) {
            this.deliveredAt = deliveredAt;
            return this;
        }

        public ShipmentReadEntityBuilder courierCode(final String courierCode) {
            this.courierCode = courierCode;
            return this;
        }

        public ShipmentReadEntityBuilder courierName(final String courierName) {
            this.courierName = courierName;
            return this;
        }

        public ShipmentReadEntityBuilder incidentReported(final Boolean incidentReported) {
            this.incidentReported = incidentReported;
            return this;
        }

        public ShipmentReadEntityBuilder palletTrackingNumber(final PalletTrackingNumber palletTrackingNumber) {
            this.palletTrackingNumber = palletTrackingNumber;
            return this;
        }

        public ShipmentReadEntity build() {
            return new ShipmentReadEntity(shipmentId, sender, recipient, shipmentStatus, shipmentType, shipmentRelatedId, createdAt, updatedAt, dimensions, weight, customerReference, contentDescription, declaredValue, acceptedAt, cancelledAt, cancellationReason, locked, shipmentPriority, serviceLevel, packagingType, source, paymentState, priceQuoteId, billingCustomerId, price, signatureRequired, externalId, trackingNumber, originDepartmentId, destinationDepartmentId, currentDepartmentId, plannedDeliveryAt, deliveredAt, courierCode, courierName, incidentReported, palletTrackingNumber);
        }
    }
}
