package com.warehouse.shipment.application.listener;

import java.util.List;

import org.springframework.stereotype.Component;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDerivationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDestinationChangeRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryRequestedIntegrationEvent;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;

@Component
public class ShipmentDeliveryRequestTranslator {

    @IntegrationEventTranslation
    public List<DeliveryRequestedIntegrationEvent> translate(final ShipmentCreated event) {
        return event.getDeliveryPlan().map(plan -> creation(event, plan))
                .or(() -> event.getDerivation().map(derivation -> derivation(event, derivation)))
                .stream()
                .toList();
    }

    @IntegrationEventTranslation
    public List<DeliveryRequestedIntegrationEvent> translate(final ShipmentDestinationChanged event) {
        return event.getDestinationDepartmentId()
                .<DeliveryRequestedIntegrationEvent>map(departmentId ->
                        new DeliveryDestinationChangeRequestedIntegrationEvent(target(event.shipmentId()),
                                departmentId, event.getTimestamp()))
                .stream()
                .toList();
    }

    @IntegrationEventTranslation
    public DeliveryCancellationRequestedIntegrationEvent translate(final ShipmentCanceled event) {
        return withdrawal(event);
    }

    @IntegrationEventTranslation
    public List<DeliveryCancellationRequestedIntegrationEvent> translate(final ShipmentStatusChanged event) {
        return event.getSnapshot().shipmentStatus() == ShipmentStatus.LOST ? List.of(withdrawal(event)) : List.of();
    }

    private DeliveryRequestedIntegrationEvent creation(final ShipmentCreated event, final ShipmentDeliveryPlan plan) {
        return new DeliveryCreationRequestedIntegrationEvent(target(event.shipmentId()),
                new DeliveryRouteDto(plan.originDepartmentId(), PickupMethod.valueOf(plan.pickupMethod().name()),
                        plan.pickupPointId(), plan.destinationDepartmentId(),
                        DeliveryMethod.valueOf(plan.deliveryMethod().name()), plan.deliveryPickupPointId()),
                Boolean.TRUE.equals(event.getSnapshot().signatureRequired()), event.getTimestamp());
    }

    private DeliveryRequestedIntegrationEvent derivation(final ShipmentCreated event,
                                                         final ShipmentDerivation derivation) {
        return new DeliveryDerivationRequestedIntegrationEvent(target(event.shipmentId()),
                target(derivation.sourceShipmentId()),
                derivation.type() == ShipmentDerivationType.RETURN ? DeliveryDerivationType.RETURN
                        : DeliveryDerivationType.FOLLOWING,
                derivation.destinationDepartmentId(), Boolean.TRUE.equals(event.getSnapshot().signatureRequired()),
                event.getTimestamp());
    }

    private DeliveryCancellationRequestedIntegrationEvent withdrawal(final ShipmentStatusChanged event) {
        return new DeliveryCancellationRequestedIntegrationEvent(target(event.shipmentId()),
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, event.getTimestamp());
    }

    private DeliveryTargetDto target(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }
}
