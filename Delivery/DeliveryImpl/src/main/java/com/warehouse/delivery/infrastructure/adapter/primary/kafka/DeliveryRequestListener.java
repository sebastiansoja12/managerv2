package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.delivery.api.event.DeliveryCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationCompletionRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDepartmentsChangeRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDerivationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDestinationChangeRequestedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPort;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryRequestMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;

public class DeliveryRequestListener {

    private static final String GROUP = "delivery";

    private final DeliveryPort deliveryPort;
    private final DeliveryConsolidationPort deliveryConsolidationPort;
    private final DeliveryRequestMapper mapper;

    public DeliveryRequestListener(final DeliveryPort deliveryPort,
                                   final DeliveryConsolidationPort deliveryConsolidationPort,
                                   final DeliveryRequestMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.deliveryConsolidationPort = deliveryConsolidationPort;
        this.mapper = mapper;
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryCreationRequestedIntegrationEvent request) {
        this.deliveryPort.createDelivery(this.mapper.map(request));
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryDerivationRequestedIntegrationEvent request) {
        if (request.derivationType() == DeliveryDerivationType.RETURN) {
            this.deliveryPort.createReturnDelivery(this.mapper.map(request));
        } else {
            this.deliveryPort.createFollowingDelivery(this.mapper.map(request));
        }
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryDestinationChangeRequestedIntegrationEvent request) {
        this.deliveryPort.changeActiveDestinationDepartment(this.mapper.map(request.target()),
                request.destinationDepartmentId(), request.requestedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryDepartmentsChangeRequestedIntegrationEvent request) {
        this.deliveryPort.changeActiveDepartments(this.mapper.map(request.target()), request.originDepartmentId(),
                request.destinationDepartmentId(), request.requestedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryCancellationRequestedIntegrationEvent request) {
        this.deliveryPort.notifyActiveCanceled(this.mapper.map(request.target()), request.reason(),
                request.requestedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryConsolidationRequestedIntegrationEvent request) {
        this.deliveryConsolidationPort.consolidate(this.mapper.map(request),
                this.mapper.map(request.consolidatedTargets()));
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryConsolidationCancellationRequestedIntegrationEvent request) {
        this.deliveryConsolidationPort.notifyConsolidationCanceled(this.mapper.map(request.target()),
                request.reason(), this.mapper.map(request.resumedTargets()), request.userId(), request.requestedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryConsolidationCompletionRequestedIntegrationEvent request) {
        this.deliveryConsolidationPort.notifyConsolidationCompleted(this.mapper.map(request.target()),
                request.completionDepartmentId(), this.mapper.map(request.resumedTargets()), request.userId(),
                request.requestedAt());
    }
}
