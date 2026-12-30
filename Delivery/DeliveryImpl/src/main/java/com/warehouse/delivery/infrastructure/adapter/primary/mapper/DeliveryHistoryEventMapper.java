package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.api.event.DeliveryAttemptRecordedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCanceledIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCompletedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreatedIntegrationEvent;
import com.warehouse.delivery.api.event.snapshot.DeliveryCollectionEventData;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;

public class DeliveryHistoryEventMapper {

    public DeliveryHistoryEntry map(final DeliveryChangedIntegrationEvent event) {
        final DeliveryEventData delivery = event.payload();
        return new DeliveryHistoryEntry(
                delivery.deliveryId(),
                eventType(event),
                event.occurredAt(),
                event.userId(),
                delivery.status(),
                delivery.lastStep().status(),
                delivery.lastStep().attemptResult(),
                new DeliveryOrigin(delivery.originDepartmentId(),
                        delivery.pickupMethod() == null ? null : PickupMethod.valueOf(delivery.pickupMethod()),
                        delivery.originPickupPointId()),
                new DeliveryDestination(delivery.destinationDepartmentId(),
                        DeliveryMethod.valueOf(delivery.deliveryMethod()), delivery.destinationPickupPointId()),
                delivery.supplierId() == null ? null
                        : new DeliveryCarrier(delivery.supplierId(), delivery.vehicleId()),
                collection(delivery.collectedBy()),
                new DeliveryConditions(delivery.signatureRequired(),
                        delivery.instructions() == null ? null : new DeliveryInstruction(delivery.instructions()),
                        delivery.plannedAt()),
                delivery.stepCount());
    }

    private DeliveryCollection collection(final DeliveryCollectionEventData collection) {
        return collection == null ? null : new DeliveryCollection(collection.supplierId(), collection.vehicleId(),
                collection.collectedAt(), collection.releasedAt());
    }

    private DeliveryHistoryEventType eventType(final DeliveryChangedIntegrationEvent event) {
        return switch (event) {
            case final DeliveryCreatedIntegrationEvent created -> DeliveryHistoryEventType.CREATED;
            case final DeliveryAttemptRecordedIntegrationEvent attemptRecorded ->
                    DeliveryHistoryEventType.ATTEMPT_RECORDED;
            case final DeliveryCompletedIntegrationEvent completed -> DeliveryHistoryEventType.COMPLETED;
            case final DeliveryCanceledIntegrationEvent canceled -> DeliveryHistoryEventType.CANCELED;
            default -> DeliveryHistoryEventType.MODIFIED;
        };
    }
}
