package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.event.snapshot.DeliveryCollectionEventData;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.api.event.snapshot.DeliveryStepEventData;
import com.warehouse.delivery.application.port.secondary.DeliveryEventDataMapperPort;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;

public class DeliveryEventDataMapper implements DeliveryEventDataMapperPort {

    @Override
    public DeliveryEventData map(final DeliverySnapshot delivery) {
        return new DeliveryEventData(
                delivery.deliveryId(),
                delivery.target().type().name(),
                delivery.target().id(),
                delivery.status(),
                delivery.cancelReason(),
                delivery.origin().departmentId(),
                delivery.destination().departmentId(),
                delivery.currentDepartmentId(),
                delivery.origin().method() == null ? null : delivery.origin().method().name(),
                delivery.destination().method().name(),
                delivery.origin().pickupPointId(),
                delivery.destination().pickupPointId(),
                delivery.conditions().signatureRequired(),
                delivery.conditions().instructions() == null ? null : delivery.conditions().instructions().value(),
                delivery.createdAt(),
                delivery.conditions().plannedAt(),
                delivery.closedAt(),
                supplierId(delivery.carrier()),
                vehicleId(delivery.carrier()),
                delivery.collectedBy() == null ? null : map(delivery.collectedBy()),
                delivery.steps().size(),
                map(delivery.steps().getLast()));
    }

    private DeliveryCollectionEventData map(final DeliveryCollection collection) {
        return new DeliveryCollectionEventData(collection.supplierId(), collection.vehicleId(),
                collection.collectedAt(), collection.releasedAt());
    }

    private DeliveryStepEventData map(final DeliveryStepSnapshot step) {
        return new DeliveryStepEventData(
                step.stepNumber(),
                step.status(),
                step.location() == null ? null : step.location().type(),
                step.location() == null ? null : step.location().departmentId(),
                step.location() == null ? null : step.location().pickupPointId(),
                step.attemptResult(),
                step.occurredAt(),
                step.userId(),
                supplierId(step.carrier()),
                vehicleId(step.carrier()),
                step.comment());
    }

    private SupplierId supplierId(final DeliveryCarrier carrier) {
        return carrier == null ? null : carrier.supplierId();
    }

    private VehicleId vehicleId(final DeliveryCarrier carrier) {
        return carrier == null ? null : carrier.vehicleId();
    }
}
