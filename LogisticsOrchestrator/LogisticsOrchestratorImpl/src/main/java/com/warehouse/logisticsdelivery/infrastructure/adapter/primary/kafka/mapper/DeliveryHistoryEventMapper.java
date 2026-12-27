package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka.mapper;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.logisticsdelivery.api.event.DeliveryAttemptRecordedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryCanceledIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryCompletedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryCreatedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDeliveryHistoryEntryCommand;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;

public class DeliveryHistoryEventMapper {

    public CreateDeliveryHistoryEntryCommand map(final DeliveryChangedIntegrationEvent event) {
        final DeliveryEventData payload = event.payload();
        return new CreateDeliveryHistoryEntryCommand(
                payload.deliveryId(),
                eventType(event),
                event.occurredAt(),
                event.userId(),
                payload.deliveryStatus() == null ? null : DeliveryStatus.valueOf(payload.deliveryStatus()),
                DeliveryLifecycleStatus.valueOf(payload.lifecycleStatus()),
                payload.originDepartmentId(),
                payload.destinationDepartmentId(),
                payload.pickupMethod() == null ? null : PickupMethod.valueOf(payload.pickupMethod()),
                payload.deliveryMethod() == null ? null : DeliveryMethod.valueOf(payload.deliveryMethod()),
                payload.pickupPointId(),
                payload.deliveryPickupPointId(),
                payload.supplierId(),
                payload.vehicleId(),
                payload.signatureRequired(),
                payload.instructions(),
                payload.plannedAt(),
                payload.stepCount(),
                payload.collectedBy() == null ? null : payload.collectedBy().supplierId(),
                payload.collectedBy() == null ? null : payload.collectedBy().vehicleId(),
                payload.collectedBy() == null ? null : payload.collectedBy().collectedAt());
    }

    private DeliveryHistoryEventType eventType(final DeliveryChangedIntegrationEvent event) {
        return switch (event) {
            case final DeliveryCreatedIntegrationEvent ignored -> DeliveryHistoryEventType.CREATED;
            case final DeliveryAttemptRecordedIntegrationEvent ignored -> DeliveryHistoryEventType.ATTEMPT_RECORDED;
            case final DeliveryCompletedIntegrationEvent ignored -> DeliveryHistoryEventType.COMPLETED;
            case final DeliveryCanceledIntegrationEvent ignored -> DeliveryHistoryEventType.CANCELED;
            default -> DeliveryHistoryEventType.MODIFIED;
        };
    }
}
