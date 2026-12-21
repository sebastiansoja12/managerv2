package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import java.util.Optional;
import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.command.CompleteHandedOverDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.ApplyShipmentStatusCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDerivedDeliveryCommand;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentStatusDeliveryStrategyResolver;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.shipment.api.event.ShipmentHandedOverIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDestinationChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentStatusChangedIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryData;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import org.springframework.stereotype.Component;

@Component
public class ShipmentDeliveryEventListener {

    private final DeliveryPort deliveryPort;
    private final ShipmentStatusDeliveryStrategyResolver shipmentStatusDeliveryStrategyResolver;

    public ShipmentDeliveryEventListener(final DeliveryPort deliveryPort,
                                         final ShipmentStatusDeliveryStrategyResolver shipmentStatusDeliveryStrategyResolver) {
        this.deliveryPort = deliveryPort;
        this.shipmentStatusDeliveryStrategyResolver = shipmentStatusDeliveryStrategyResolver;
    }

    @IntegrationEventListener(group = "logistics-orchestrator")
    public void handle(final ShipmentCreatedIntegrationEvent event) {
        final ShipmentDeliveryData delivery = event.delivery();
        final ShipmentEventData payload = event.payload();
        if (delivery == null) {
            final CreateDerivedDeliveryCommand command = new CreateDerivedDeliveryCommand(payload.shipmentId(),
                    payload.signatureRequired(), event.userId(), event.derivedDestinationDepartmentId());
            deliveryPort.createDerivedDelivery(command);
            return;
        }
        final CreateDeliveryCommand command = new CreateDeliveryCommand(
                payload.shipmentId(),
                delivery.originDepartmentId(),
                delivery.destinationDepartmentId(),
                delivery.pickupMethod() == null ? null : PickupMethod.valueOf(delivery.pickupMethod().name()),
                delivery.deliveryMethod() == null ? null : DeliveryMethod.valueOf(delivery.deliveryMethod().name()),
                delivery.pickupPointId(),
                delivery.deliveryPickupPointId(),
                null,
                payload.signatureRequired(),
                event.userId());
        deliveryPort.createDelivery(command);
    }

    @IntegrationEventListener(group = "logistics-orchestrator")
    public void handle(final ShipmentCanceledIntegrationEvent event) {
        deliveryPort.cancelShipmentDeliveries(event.payload().shipmentId());
    }

    @IntegrationEventListener(group = "logistics-orchestrator")
    public void handle(final ShipmentHandedOverIntegrationEvent event) {
        deliveryPort.completeHandedOverDelivery(
                new CompleteHandedOverDeliveryCommand(event.shipmentId(), event.signatureId(),
                        Optional.ofNullable(event.handoverReceipt())
                                .map(receipt -> new HandoverReceipt(receipt.handoverPlace(), receipt.receivedBy(),
                                        receipt.note()))
                                .orElse(null)));
    }

    @IntegrationEventListener(group = "logistics-orchestrator")
    public void handle(final ShipmentDestinationChangedIntegrationEvent event) {
        if (event.destinationDepartmentId() != null) {
            deliveryPort.changeDestinationDepartment(event.payload().shipmentId(), event.destinationDepartmentId());
        }
    }

    @IntegrationEventListener(group = "logistics-orchestrator")
    public void handle(final ShipmentStatusChangedIntegrationEvent event) {
        final ShipmentEventData payload = event.payload();
        final ApplyShipmentStatusCommand command = new ApplyShipmentStatusCommand(payload.shipmentId(),
                payload.shipmentStatus(), payload.shipmentRelatedId(), payload.signatureRequired(), event.userId(),
                event.departmentId());
        shipmentStatusDeliveryStrategyResolver.resolve(payload.shipmentStatus())
                .ifPresent(strategy -> strategy.apply(command));
    }
}
