package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import com.warehouse.shipment.domain.vo.CustomerReference;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.PricedShipment;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

public class ShipmentFactory {

    private static final Set<ShipmentStatus> INITIAL_STATUSES =
            Set.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED);

    public Shipment create(final ShipmentId shipmentId,
                           final Party sender,
                           final Party recipient,
                           final TrackingNumber trackingNumber,
                           final ShipmentStatus initialStatus,
                           final ShipmentPriority shipmentPriority,
                           final ShipmentServiceLevel serviceLevel,
                           final PackagingType packagingType,
                           final ShipmentSource source,
                           final Dimensions dimensions,
                           final Weight weight,
                           final CustomerReference customerReference,
                           final String contentDescription,
                           final Money declaredValue,
                           final BillingCustomerId billingCustomerId,
                           final PricedShipment pricedShipment) {
        ensureNewShipmentData(shipmentId, sender, recipient, trackingNumber, initialStatus);
        final boolean paymentRequired = pricedShipment != null;
        if (paymentRequired && (pricedShipment.quoteId() == null || pricedShipment.gross() == null)) {
            throw new ShipmentModificationException("Priced shipment requires price quote and gross price");
        }
        final LocalDateTime now = LocalDateTime.now();
        return new Shipment(shipmentId, sender, recipient, initialStatus, ShipmentType.PARENT, null,
                paymentRequired ? pricedShipment.gross() : null, now, now, false, false, shipmentPriority,
                trackingNumber, ExternalId.randomUUID(), null, null, null, dimensions, weight, customerReference,
                contentDescription, declaredValue, serviceLevel, packagingType,
                source == null ? ShipmentSource.WEB : source,
                paymentRequired ? PaymentState.UNPAID : PaymentState.NOT_REQUIRED,
                paymentRequired ? pricedShipment.quoteId() : null, billingCustomerId, false, null);
    }

    public Shipment createSplitParent(final Shipment childShipment,
                                      final ShipmentId parentShipmentId,
                                      final TrackingNumber trackingNumber,
                                      final ShipmentStatus initialStatus) {
        ensureNewShipmentData(parentShipmentId, childShipment.getSender(), childShipment.getRecipient(),
                trackingNumber, initialStatus);
        final LocalDateTime now = LocalDateTime.now();
        return new Shipment(parentShipmentId, childShipment.getSender(), childShipment.getRecipient(), initialStatus,
                ShipmentType.CHILD, childShipment.getShipmentId(), childShipment.getPrice(), now, now, false,
                Boolean.TRUE.equals(childShipment.getSignatureRequired()), childShipment.getShipmentPriority(),
                trackingNumber, ExternalId.randomUUID(), null, null, null, null, null, null, null, null,
                ShipmentServiceLevel.STANDARD, null, ShipmentSource.WEB, PaymentState.NOT_REQUIRED, null, null,
                false, null);
    }

    private void ensureNewShipmentData(final ShipmentId shipmentId,
                                       final Party sender,
                                       final Party recipient,
                                       final TrackingNumber trackingNumber,
                                       final ShipmentStatus initialStatus) {
        Objects.requireNonNull(shipmentId, "shipmentId is required");
        Objects.requireNonNull(sender, "sender is required");
        Objects.requireNonNull(recipient, "recipient is required");
        Objects.requireNonNull(trackingNumber, "trackingNumber is required");
        if (!INITIAL_STATUSES.contains(initialStatus)) {
            throw new ShipmentModificationException("Shipment cannot be created with status " + initialStatus);
        }
    }
}
