package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.vo.CustomerReference;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.LengthUnit;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.WeightUnit;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public final class ShipmentFixture {

    static final PriceQuoteId PRICE_QUOTE_ID = new PriceQuoteId(77L);

    private ShipmentFixture() {
    }

    public static Builder builder() {
        return new Builder();
    }

    static Shipment unpaidCreated() {
        return shipment(ShipmentStatus.CREATED, PaymentState.UNPAID, PRICE_QUOTE_ID);
    }

    static Shipment unpaid(final ShipmentStatus shipmentStatus) {
        return shipment(shipmentStatus, PaymentState.UNPAID, PRICE_QUOTE_ID);
    }

    static Shipment paymentNotRequired(final ShipmentStatus shipmentStatus) {
        return shipment(shipmentStatus, PaymentState.NOT_REQUIRED, null);
    }

    static ShipmentWorkflowSettings closedCancellationWindow() {
        return new ShipmentWorkflowSettings(ShipmentStatus.CREATED, ShipmentServiceLevel.STANDARD, false, true,
                false, 0, "16:00");
    }

    private static Shipment shipment(final ShipmentStatus shipmentStatus, final PaymentState paymentState,
                                     final PriceQuoteId priceQuoteId) {
        return builder()
                .sender(party("Jan"))
                .recipient(party("Anna"))
                .price(new Money(new BigDecimal("24.60"), Currency.PLN))
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(new TrackingNumber("MGR-1"))
                .shipmentStatus(shipmentStatus)
                .dimensions(new Dimensions(new BigDecimal("20"), new BigDecimal("20"), new BigDecimal("20"),
                        LengthUnit.CM))
                .weight(new Weight(new BigDecimal("2"), WeightUnit.KG))
                .paymentState(paymentState)
                .priceQuoteId(priceQuoteId)
                .build();
    }

    private static Party party(final String firstName) {
        return Party.builder()
                .firstName(firstName)
                .lastName("Kowalski")
                .email("test@test.pl")
                .telephoneNumber("123456789")
                .city("Warszawa")
                .street("Prosta 1")
                .postalCode("00-001")
                .countryCode(CountryCode.PL)
                .build();
    }

    public static final class Builder {

        private ShipmentId shipmentId = new ShipmentId(1L);
        private Party sender;
        private Party recipient;
        private ShipmentStatus shipmentStatus = ShipmentStatus.CREATED;
        private ShipmentType shipmentType;
        private ShipmentId shipmentRelatedId;
        private Money price;
        private final LocalDateTime createdAt = LocalDateTime.now();
        private Boolean locked = false;
        private boolean signatureRequired;
        private ShipmentPriority shipmentPriority;
        private TrackingNumber trackingNumber;
        private ExternalId<UUID> externalShipmentId = ExternalId.randomUUID();
        private LocalDateTime acceptedAt;
        private Dimensions dimensions;
        private Weight weight;
        private CustomerReference customerReference;
        private String contentDescription;
        private Money declaredValue;
        private ShipmentServiceLevel serviceLevel = ShipmentServiceLevel.STANDARD;
        private PackagingType packagingType;
        private ShipmentSource source = ShipmentSource.WEB;
        private PaymentState paymentState = PaymentState.NOT_REQUIRED;
        private PriceQuoteId priceQuoteId;
        private BillingCustomerId billingCustomerId;
        private boolean incidentOpen;
        private Long version;

        private Builder() {
        }

        public Builder incidentOpen(final boolean incidentOpen) {
            this.incidentOpen = incidentOpen;
            return this;
        }

        public Builder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public Builder sender(final Party sender) {
            this.sender = sender;
            return this;
        }

        public Builder recipient(final Party recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public Builder shipmentType(final ShipmentType shipmentType) {
            this.shipmentType = shipmentType;
            return this;
        }

        public Builder shipmentRelatedId(final ShipmentId shipmentRelatedId) {
            this.shipmentRelatedId = shipmentRelatedId;
            return this;
        }

        public Builder price(final Money price) {
            this.price = price;
            return this;
        }

        public Builder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public Builder signatureRequired(final boolean signatureRequired) {
            this.signatureRequired = signatureRequired;
            return this;
        }

        public Builder shipmentPriority(final ShipmentPriority shipmentPriority) {
            this.shipmentPriority = shipmentPriority;
            return this;
        }

        public Builder trackingNumber(final TrackingNumber trackingNumber) {
            this.trackingNumber = trackingNumber;
            return this;
        }

        public Builder externalShipmentId(final ExternalId<UUID> externalShipmentId) {
            this.externalShipmentId = externalShipmentId;
            return this;
        }

        public Builder acceptedAt(final LocalDateTime acceptedAt) {
            this.acceptedAt = acceptedAt;
            return this;
        }

        public Builder dimensions(final Dimensions dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public Builder weight(final Weight weight) {
            this.weight = weight;
            return this;
        }

        public Builder customerReference(final CustomerReference customerReference) {
            this.customerReference = customerReference;
            return this;
        }

        public Builder contentDescription(final String contentDescription) {
            this.contentDescription = contentDescription;
            return this;
        }

        public Builder declaredValue(final Money declaredValue) {
            this.declaredValue = declaredValue;
            return this;
        }

        public Builder serviceLevel(final ShipmentServiceLevel serviceLevel) {
            this.serviceLevel = serviceLevel;
            return this;
        }

        public Builder packagingType(final PackagingType packagingType) {
            this.packagingType = packagingType;
            return this;
        }

        public Builder source(final ShipmentSource source) {
            this.source = source;
            return this;
        }

        public Builder paymentState(final PaymentState paymentState) {
            this.paymentState = paymentState;
            return this;
        }

        public Builder priceQuoteId(final PriceQuoteId priceQuoteId) {
            this.priceQuoteId = priceQuoteId;
            return this;
        }

        public Builder billingCustomerId(final BillingCustomerId billingCustomerId) {
            this.billingCustomerId = billingCustomerId;
            return this;
        }

        public Builder version(final Long version) {
            this.version = version;
            return this;
        }

        public Shipment build() {
            final ShipmentType resolvedShipmentType = shipmentType != null ? shipmentType
                    : shipmentRelatedId != null ? ShipmentType.CHILD : ShipmentType.PARENT;
            return Shipment.rehydrate(shipmentId, sender, recipient, shipmentStatus, resolvedShipmentType,
                    shipmentRelatedId, price, createdAt, createdAt, locked, signatureRequired, shipmentPriority,
                    trackingNumber, externalShipmentId, acceptedAt, null, null, dimensions, weight,
                    customerReference, contentDescription, declaredValue, serviceLevel, packagingType, source,
                    paymentState, priceQuoteId, billingCustomerId, incidentOpen, version);
        }
    }
}
