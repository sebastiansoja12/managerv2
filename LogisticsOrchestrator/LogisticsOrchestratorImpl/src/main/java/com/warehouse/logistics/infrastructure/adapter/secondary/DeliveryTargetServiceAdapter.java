package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.logistics.application.port.secondary.CollectShipmentDeliveryRequest;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;

public class DeliveryTargetServiceAdapter implements DeliveryServicePort {

    private final DeliveryApiService deliveryApiService;
    private final ShipmentLogisticsApiService shipmentLogisticsApiService;
    private final IntegrationEventPublisher integrationEventPublisher;
    private final TransactionOperations transactionOperations;

    public DeliveryTargetServiceAdapter(final DeliveryApiService deliveryApiService,
                                        final ShipmentLogisticsApiService shipmentLogisticsApiService,
                                        final IntegrationEventPublisher integrationEventPublisher,
                                        final TransactionOperations transactionOperations) {
        this.deliveryApiService = deliveryApiService;
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
        this.integrationEventPublisher = integrationEventPublisher;
        this.transactionOperations = transactionOperations;
    }

    @Override
    public ShipmentCourierAssignment getCourierAssignment(final ShipmentId shipmentId) {
        final DeliveryDto delivery = this.deliveryApiService.getLatestDelivery(target(shipmentId));
        return new ShipmentCourierAssignment(shipmentId, delivery.supplierId(), delivery.currentDepartmentId(),
                delivery.route().destinationDepartmentId());
    }

    @Override
    public Optional<SupplierId> findAssignedCourier(final TrackingNumber trackingNumber) {
        return this.shipmentLogisticsApiService.findShipmentId(trackingNumber)
                .map(this::target)
                .flatMap(this.deliveryApiService::findActiveDelivery)
                .map(DeliveryDto::supplierId);
    }

    @Override
    public void collectShipmentDelivery(final CollectShipmentDeliveryRequest collectShipmentDeliveryRequest) {
        final DeliveryTargetCollectedIntegrationEvent collectionRequest = new DeliveryTargetCollectedIntegrationEvent(
                target(collectShipmentDeliveryRequest.shipmentId()), collectShipmentDeliveryRequest.supplierId(),
                collectShipmentDeliveryRequest.vehicleId(), Instant.now());
        this.transactionOperations.executeWithoutResult(
                status -> this.integrationEventPublisher.publish(collectionRequest));
    }

    private DeliveryTargetDto target(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }
}
