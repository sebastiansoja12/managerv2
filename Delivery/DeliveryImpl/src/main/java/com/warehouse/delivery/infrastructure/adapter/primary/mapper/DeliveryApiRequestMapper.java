package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSort;
import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AttachSignatureApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SearchCourierIntakesApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SearchDeliveriesApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SortDirection;

import java.time.LocalDateTime;
import java.util.List;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AssignCourierApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CreateDeliveryApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryConditionsApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryDestinationApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryOriginApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryTargetApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DepartmentIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeriveDeliveryApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.PickupPointIdDto;

public class DeliveryApiRequestMapper {

    public CreateDeliveryCommand map(final CreateDeliveryApiRequest request, final UserId userId) {
        return new CreateDeliveryCommand(map(request.target()),
                new DeliveryOrigin(map(request.originDepartmentId()), request.pickupMethod(),
                        map(request.originPickupPointId())),
                new DeliveryDestination(map(request.destinationDepartmentId()), request.deliveryMethod(),
                        map(request.destinationPickupPointId())),
                null, new DeliveryConditions(request.signatureRequired(), null, null), userId, null);
    }

    public DeriveDeliveryCommand map(final DeriveDeliveryApiRequest request, final UserId userId) {
        return new DeriveDeliveryCommand(map(request.target()), map(request.source()),
                request.derivationType(), map(request.destinationDepartmentId()), request.signatureRequired(),
                userId, null);
    }

    public DeliveryCarrier map(final AssignCourierApiRequest request) {
        return new DeliveryCarrier(new SupplierId(request.supplierId().value()),
                request.vehicleId() == null ? null : new VehicleId(request.vehicleId().value()));
    }

    public DeliveryOrigin map(final DeliveryOriginApiDto origin) {
        return new DeliveryOrigin(map(origin.departmentId()), origin.method(), map(origin.pickupPointId()));
    }

    public DeliveryDestination map(final DeliveryDestinationApiDto destination) {
        return new DeliveryDestination(map(destination.departmentId()), destination.method(),
                map(destination.pickupPointId()));
    }

    public DeliveryConditions map(final DeliveryConditionsApiDto conditions) {
        return new DeliveryConditions(conditions.signatureRequired(),
                conditions.instructions() == null ? null : new DeliveryInstruction(conditions.instructions()),
                conditions.plannedAt());
    }

    public SearchDeliveriesCommand map(final SearchDeliveriesApiRequest request) {
        return new SearchDeliveriesCommand(request.page(), request.size(),
                new DeliveryReadFilter(List.of(), request.text(), request.statuses(),
                        Boolean.TRUE.equals(request.hideCanceled()), Boolean.TRUE.equals(request.hideClosed()),
                        request.lastStepStatuses(), request.attemptResults(), request.targetType(), request.method(),
                        departmentId(request.departmentId()), departmentId(request.currentDepartmentId()),
                        Boolean.TRUE.equals(request.missingDestination()), request.createdFrom(),
                        request.createdTo()),
                new DeliveryReadSort(request.sort(), request.direction() == SortDirection.ASC));
    }

    public SearchCourierIntakesCommand map(final SearchCourierIntakesApiRequest request) {
        return new SearchCourierIntakesCommand(request.page(), request.size(),
                request.supplierId() == null ? null : new SupplierId(request.supplierId()),
                departmentId(request.departmentId()), request.targetType(), request.broughtFrom(),
                request.broughtTo());
    }

    public DeliveryStepContext stepContext(final UserId userId) {
        return new DeliveryStepContext(userId, null, LocalDateTime.now());
    }

    public SignatureId map(final AttachSignatureApiRequest request) {
        return new SignatureId(request.signatureId().value());
    }

    private DeliveryTarget map(final DeliveryTargetApiDto target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    private DepartmentId departmentId(final Long value) {
        return value == null ? null : new DepartmentId(value);
    }

    private DepartmentId map(final DepartmentIdDto departmentId) {
        return departmentId == null ? null : new DepartmentId(departmentId.value());
    }

    private PickupPointId map(final PickupPointIdDto pickupPointId) {
        return pickupPointId == null ? null : new PickupPointId(pickupPointId.value());
    }
}
