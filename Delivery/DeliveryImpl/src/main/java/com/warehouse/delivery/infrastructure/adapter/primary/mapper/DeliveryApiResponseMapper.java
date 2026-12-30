package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryLocation;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.HandoverReceipt;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryCarrierApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryCollectionApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryConditionsApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryDestinationApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryDetailsApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryListItemApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryLocationApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryOriginApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryPageApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryStepApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryStepIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryTargetApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DepartmentIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.HandoverReceiptApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.PickupPointIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SignatureIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SupplierIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.UserIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.VehicleIdDto;

public class DeliveryApiResponseMapper {

    public DeliveryPageApiResponse map(final DeliveryReadPage page) {
        return new DeliveryPageApiResponse(page.items().stream().map(this::map).toList(), page.page(), page.size(),
                page.hasNext());
    }

    public DeliveryDetailsApiResponse map(final DeliverySnapshot delivery) {
        return new DeliveryDetailsApiResponse(new DeliveryIdDto(delivery.deliveryId().getId()), map(delivery.target()),
                delivery.status(), delivery.cancelReason(),
                new DeliveryOriginApiDto(map(delivery.origin().departmentId()), delivery.origin().method(),
                        map(delivery.origin().pickupPointId())),
                new DeliveryDestinationApiDto(map(delivery.destination().departmentId()),
                        delivery.destination().method(), map(delivery.destination().pickupPointId())),
                map(delivery.carrier()), map(delivery.collectedBy()), map(delivery.currentDepartmentId()),
                delivery.acceptedAt(), map(delivery.conditions()), delivery.createdAt(), delivery.closedAt(),
                delivery.steps().stream().map(this::map).toList());
    }

    private DeliveryListItemApiDto map(final DeliveryReadItem item) {
        return new DeliveryListItemApiDto(new DeliveryIdDto(item.deliveryId().getId()), map(item.target()),
                item.status(), map(item.originDepartmentId()), map(item.destinationDepartmentId()),
                map(item.currentDepartmentId()), item.method(), item.stepCount(), item.createdAt(), item.closedAt(),
                item.supplierId() == null ? null : new SupplierIdDto(item.supplierId().value()),
                item.lastStepStatus(), item.attemptResult());
    }

    private DeliveryStepApiDto map(final DeliveryStepSnapshot step) {
        return new DeliveryStepApiDto(new DeliveryStepIdDto(step.id().value()), step.stepNumber(), step.status(),
                map(step.location()), step.attemptResult(), step.occurredAt(), map(step.userId()),
                map(step.carrier()), step.comment(), map(step.signatureId()), map(step.handoverReceipt()));
    }

    private DeliveryTargetApiDto map(final DeliveryTarget target) {
        return new DeliveryTargetApiDto(target.type(), target.id());
    }

    private DeliveryLocationApiDto map(final DeliveryLocation location) {
        return location == null ? null : new DeliveryLocationApiDto(location.type(), map(location.departmentId()),
                map(location.pickupPointId()));
    }

    private DeliveryCarrierApiDto map(final DeliveryCarrier carrier) {
        return carrier == null ? null : new DeliveryCarrierApiDto(new SupplierIdDto(carrier.supplierId().value()),
                map(carrier.vehicleId()));
    }

    private DeliveryCollectionApiDto map(final DeliveryCollection collection) {
        return collection == null ? null : new DeliveryCollectionApiDto(
                new SupplierIdDto(collection.supplierId().value()), map(collection.vehicleId()),
                collection.collectedAt(), collection.releasedAt());
    }

    private DeliveryConditionsApiDto map(final DeliveryConditions conditions) {
        return conditions == null ? null : new DeliveryConditionsApiDto(conditions.signatureRequired(),
                conditions.instructions() == null ? null : conditions.instructions().value(), conditions.plannedAt());
    }

    private HandoverReceiptApiDto map(final HandoverReceipt receipt) {
        return receipt == null ? null : new HandoverReceiptApiDto(receipt.handoverPlace(), receipt.receivedBy(),
                receipt.note());
    }

    private DepartmentIdDto map(final DepartmentId departmentId) {
        return departmentId == null ? null : new DepartmentIdDto(departmentId.getValue());
    }

    private PickupPointIdDto map(final PickupPointId pickupPointId) {
        return pickupPointId == null ? null : new PickupPointIdDto(pickupPointId.value());
    }

    private VehicleIdDto map(final VehicleId vehicleId) {
        return vehicleId == null ? null : new VehicleIdDto(vehicleId.value());
    }

    private UserIdDto map(final UserId userId) {
        return userId == null ? null : new UserIdDto(userId.value());
    }

    private SignatureIdDto map(final SignatureId signatureId) {
        return signatureId == null ? null : new SignatureIdDto(signatureId.getValue());
    }
}
