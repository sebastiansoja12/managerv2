package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryLocation;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.HandoverReceipt;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryCarrierEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryCollectionEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryConditionsEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryDestinationEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryLocationEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryOriginEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryTargetEmbeddable;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.HandoverReceiptEmbeddable;

class DeliveryEmbeddableMapper {

    DeliveryTargetEmbeddable toEmbeddable(final DeliveryTarget target) {
        return new DeliveryTargetEmbeddable(target.type(), target.id());
    }

    DeliveryTarget toDomain(final DeliveryTargetEmbeddable target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    DeliveryOriginEmbeddable toEmbeddable(final DeliveryOrigin origin) {
        return new DeliveryOriginEmbeddable(origin.departmentId(), origin.method(),
                origin.pickupPointId());
    }

    DeliveryOrigin toDomain(final DeliveryOriginEmbeddable origin) {
        return origin == null ? new DeliveryOrigin(null, null, null)
                : new DeliveryOrigin(origin.departmentId(), origin.method(), origin.pickupPointId());
    }

    DeliveryDestinationEmbeddable toEmbeddable(final DeliveryDestination destination) {
        return new DeliveryDestinationEmbeddable(destination.departmentId(), destination.method(),
                destination.pickupPointId());
    }

    DeliveryDestination toDomain(final DeliveryDestinationEmbeddable destination) {
        return new DeliveryDestination(destination.departmentId(), destination.method(),
                destination.pickupPointId());
    }

    DeliveryCarrierEmbeddable toEmbeddable(final DeliveryCarrier carrier) {
        return carrier == null ? null
                : new DeliveryCarrierEmbeddable(carrier.supplierId(), carrier.vehicleId());
    }

    DeliveryCarrier toDomain(final DeliveryCarrierEmbeddable carrier) {
        return carrier == null ? null
                : new DeliveryCarrier(carrier.supplierId(), carrier.vehicleId());
    }

    DeliveryCollectionEmbeddable toEmbeddable(final DeliveryCollection collection) {
        return collection == null ? null
                : new DeliveryCollectionEmbeddable(collection.supplierId(), collection.vehicleId(),
                collection.collectedAt(), collection.releasedAt());
    }

    DeliveryCollection toDomain(final DeliveryCollectionEmbeddable collection) {
        return collection == null ? null
                : new DeliveryCollection(collection.supplierId(), collection.vehicleId(),
                collection.collectedAt(), collection.releasedAt());
    }

    DeliveryConditionsEmbeddable toEmbeddable(final DeliveryConditions conditions) {
        return new DeliveryConditionsEmbeddable(conditions.signatureRequired(),
                conditions.instructions() == null ? null : conditions.instructions().value(), conditions.plannedAt());
    }

    DeliveryConditions toDomain(final DeliveryConditionsEmbeddable conditions) {
        return new DeliveryConditions(conditions.signatureRequired(),
                conditions.instructions() == null ? null : new DeliveryInstruction(conditions.instructions()),
                conditions.plannedAt());
    }

    DeliveryLocationEmbeddable toEmbeddable(final DeliveryLocation location) {
        return location == null ? null
                : new DeliveryLocationEmbeddable(location.type(), location.departmentId(),
                location.pickupPointId());
    }

    DeliveryLocation toDomain(final DeliveryLocationEmbeddable location) {
        return location == null ? null
                : new DeliveryLocation(location.type(), location.currentDepartmentId(),
                location.pickupPointId());
    }

    HandoverReceiptEmbeddable toEmbeddable(final HandoverReceipt receipt) {
        return receipt == null ? null
                : new HandoverReceiptEmbeddable(receipt.handoverPlace(), receipt.receivedBy(),
                receipt.note());
    }

    HandoverReceipt toDomain(final HandoverReceiptEmbeddable receipt) {
        return receipt == null ? null
                : new HandoverReceipt(receipt.handoverPlace(), receipt.receivedBy(), receipt.note());
    }
}
