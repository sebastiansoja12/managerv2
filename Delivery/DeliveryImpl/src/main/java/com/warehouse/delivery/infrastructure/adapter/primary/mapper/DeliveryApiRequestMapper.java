package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CreateDeliveryApiRequest;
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
                map(request.destinationDepartmentId()), request.signatureRequired(), userId, null);
    }

    private DeliveryTarget map(final DeliveryTargetApiDto target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    private DepartmentId map(final DepartmentIdDto departmentId) {
        return departmentId == null ? null : new DepartmentId(departmentId.value());
    }

    private PickupPointId map(final PickupPointIdDto pickupPointId) {
        return pickupPointId == null ? null : new PickupPointId(pickupPointId.value());
    }
}
