package com.warehouse.shipment.application.listener;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import java.util.List;

import org.springframework.stereotype.Component;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetAttemptFailedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDeliveredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDestinationChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetReturnCanceledIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetSentOutIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetWithdrawnIntegrationEvent;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.shipment.domain.event.ShipmentAcceptedInDepartment;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentExceptionReported;
import com.warehouse.shipment.domain.event.ShipmentHandedOver;
import com.warehouse.shipment.domain.event.ShipmentRejected;
import com.warehouse.shipment.domain.event.ShipmentReturnCanceled;
import com.warehouse.shipment.domain.event.ShipmentSentOutForDelivery;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;

@Component
public class ShipmentDeliveryEventTranslator {

    @IntegrationEventTranslation
    public List<DeliveryTargetIntegrationEvent> translate(final ShipmentCreated event) {
        return event.getDeliveryPlan().map(plan -> creation(event, plan))
                .or(() -> event.getDerivation().map(derivation -> derivation(event, derivation)))
                .stream()
                .toList();
    }

    @IntegrationEventTranslation
    public DeliveryTargetDestinationChangedIntegrationEvent translate(final ShipmentDestinationChanged event) {
        return new DeliveryTargetDestinationChangedIntegrationEvent(target(event.shipmentId()),
                event.getDestinationDepartmentId(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetAcceptedIntegrationEvent translate(final ShipmentAcceptedInDepartment event) {
        return new DeliveryTargetAcceptedIntegrationEvent(target(event.shipmentId()), event.getSupplierId(),
                event.getVehicleId(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetSentOutIntegrationEvent translate(final ShipmentSentOutForDelivery event) {
        return new DeliveryTargetSentOutIntegrationEvent(target(event.shipmentId()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public List<DeliveryTargetAttemptFailedIntegrationEvent> translate(final ShipmentExceptionReported event) {
        return event.getExceptionType() == ShipmentExceptionType.DELIVERY_ATTEMPT_FAILED
                ? List.of(new DeliveryTargetAttemptFailedIntegrationEvent(target(event.getSnapshot().shipmentId()),
                        DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, null, event.getTimestamp()))
                : List.of();
    }

    @IntegrationEventTranslation
    public DeliveryTargetAttemptFailedIntegrationEvent translate(final ShipmentRejected event) {
        return new DeliveryTargetAttemptFailedIntegrationEvent(target(event.getSnapshot().shipmentId()),
                DeliveryAttemptResult.REJECTED, event.getRejectReason(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetDeliveredIntegrationEvent translate(final ShipmentHandedOver event) {
        return completion(event, event.getSignatureId(), event.getHandoverReceipt());
    }

    @IntegrationEventTranslation
    public DeliveryTargetDeliveredIntegrationEvent translate(final ShipmentDelivered event) {
        return completion(event, null, event.getHandoverReceipt());
    }

    @IntegrationEventTranslation
    public DeliveryTargetWithdrawnIntegrationEvent translate(final ShipmentCanceled event) {
        return withdrawal(event);
    }

    @IntegrationEventTranslation
    public DeliveryTargetReturnCanceledIntegrationEvent translate(final ShipmentReturnCanceled event) {
        return new DeliveryTargetReturnCanceledIntegrationEvent(target(event.shipmentId()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public List<DeliveryTargetWithdrawnIntegrationEvent> translate(final ShipmentStatusChanged event) {
        return event.getSnapshot().shipmentStatus() == ShipmentStatus.LOST ? List.of(withdrawal(event)) : List.of();
    }

    private DeliveryTargetIntegrationEvent creation(final ShipmentCreated event, final ShipmentDeliveryPlan plan) {
        return new DeliveryTargetRegisteredIntegrationEvent(target(event.shipmentId()),
                new DeliveryRouteDto(plan.originDepartmentId(), PickupMethod.valueOf(plan.pickupMethod().name()),
                        plan.pickupPointId(), plan.destinationDepartmentId(),
                        DeliveryMethod.valueOf(plan.deliveryMethod().name()), plan.deliveryPickupPointId()),
                Boolean.TRUE.equals(event.getSnapshot().signatureRequired()), event.getTimestamp());
    }

    private DeliveryTargetIntegrationEvent derivation(final ShipmentCreated event,
                                                      final ShipmentDerivation derivation) {
        return new DeliveryTargetDerivedIntegrationEvent(target(event.shipmentId()),
                target(derivation.sourceShipmentId()),
                DeliveryDerivationType.valueOf(derivation.type().name()),
                Boolean.TRUE.equals(event.getSnapshot().signatureRequired()),
                event.getTimestamp());
    }

    private DeliveryTargetWithdrawnIntegrationEvent withdrawal(final ShipmentStatusChanged event) {
        return new DeliveryTargetWithdrawnIntegrationEvent(target(event.shipmentId()),
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, event.getTimestamp());
    }

    private DeliveryTargetDeliveredIntegrationEvent completion(final ShipmentStatusChanged event,
                                                               final SignatureId signatureId,
                                                               final HandoverReceipt handoverReceipt) {
        return new DeliveryTargetDeliveredIntegrationEvent(target(event.shipmentId()), signatureId,
                handoverReceipt == null ? null : new DeliveryHandoverReceiptDto(handoverReceipt.handoverPlace(),
                        handoverReceipt.receivedBy(), handoverReceipt.note()), event.getTimestamp());
    }

    private DeliveryTargetDto target(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }
}
