package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetAttemptFailedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDeliveredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDepartmentsChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDestinationChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetReturnCanceledIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetSentOutIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetWithdrawnIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidationRevertedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPort;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryTargetEventMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;

public class DeliveryTargetEventListener {

    private static final String GROUP = "delivery";

    private final DeliveryPort deliveryPort;
    private final DeliveryConsolidationPort deliveryConsolidationPort;
    private final DeliveryTargetEventMapper mapper;

    public DeliveryTargetEventListener(final DeliveryPort deliveryPort,
                                       final DeliveryConsolidationPort deliveryConsolidationPort,
                                       final DeliveryTargetEventMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.deliveryConsolidationPort = deliveryConsolidationPort;
        this.mapper = mapper;
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetRegisteredIntegrationEvent event) {
        this.deliveryPort.createDelivery(this.mapper.map(event));
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetDerivedIntegrationEvent event) {
        this.deliveryPort.createDerivedDelivery(this.mapper.map(event));
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetDestinationChangedIntegrationEvent event) {
        this.deliveryPort.changeDestinationDepartment(this.mapper.map(event.target()),
                event.destinationDepartmentId(), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetDepartmentsChangedIntegrationEvent event) {
        this.deliveryPort.changeDepartments(this.mapper.map(event.target()), event.originDepartmentId(),
                event.destinationDepartmentId(), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetCollectedIntegrationEvent event) {
        this.deliveryPort.notifyCollected(this.mapper.map(event.target()), this.mapper.mapContext(event),
                event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetAcceptedIntegrationEvent event) {
        this.deliveryPort.notifyAcceptedAtDepartment(this.mapper.map(event.target()), event.departmentId(),
                this.mapper.mapContext(event), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetSentOutIntegrationEvent event) {
        this.deliveryPort.notifySentOut(this.mapper.map(event.target()), this.mapper.mapContext(event),
                event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetAttemptFailedIntegrationEvent event) {
        this.deliveryPort.notifyAttemptFailed(this.mapper.map(event.target()), event.result(), event.comment(),
                this.mapper.mapContext(event), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetDeliveredIntegrationEvent event) {
        this.deliveryPort.notifyDelivered(this.mapper.map(event.target()), event.signatureId(),
                this.mapper.map(event.handoverReceipt()), this.mapper.mapContext(event), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetWithdrawnIntegrationEvent event) {
        this.deliveryPort.notifyCanceled(this.mapper.map(event.target()), event.reason(),
                event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetReturnCanceledIntegrationEvent event) {
        this.deliveryPort.notifyReturnCanceled(this.mapper.map(event.target()), event.userId(), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetsConsolidatedIntegrationEvent event) {
        this.deliveryConsolidationPort.consolidate(this.mapper.map(event),
                this.mapper.map(event.consolidatedTargets()));
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetsConsolidationRevertedIntegrationEvent event) {
        this.deliveryConsolidationPort.notifyConsolidationCanceled(this.mapper.map(event.target()),
                event.reason(), this.mapper.map(event.resumedTargets()), event.userId(), event.reportedAt());
    }

    @IntegrationEventListener(group = GROUP)
    public void handle(final DeliveryTargetsUnloadedIntegrationEvent event) {
        this.deliveryConsolidationPort.notifyConsolidationCompleted(this.mapper.map(event.target()),
                event.completionDepartmentId(), this.mapper.map(event.resumedTargets()),
                this.mapper.mapContext(event), event.reportedAt());
    }
}
