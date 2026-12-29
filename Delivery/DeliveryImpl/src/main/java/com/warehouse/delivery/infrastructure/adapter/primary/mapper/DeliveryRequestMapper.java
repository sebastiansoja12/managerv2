package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryConsolidationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDerivationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryRequestedIntegrationEvent;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public class DeliveryRequestMapper {

    public CreateDeliveryCommand map(final DeliveryCreationRequestedIntegrationEvent request) {
        return create(request, request.route(), request.signatureRequired());
    }

    public CreateDeliveryCommand map(final DeliveryConsolidationRequestedIntegrationEvent request) {
        return create(request, request.route(), false);
    }

    public DeriveDeliveryCommand map(final DeliveryDerivationRequestedIntegrationEvent request) {
        return new DeriveDeliveryCommand(map(request.target()), map(request.source()),
                request.destinationDepartmentId(), request.signatureRequired(), request.userId(),
                request.requestedAt());
    }

    public DeliveryTarget map(final DeliveryTargetDto target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    public List<DeliveryTarget> map(final List<DeliveryTargetDto> targets) {
        return targets.stream().map(this::map).toList();
    }

    private CreateDeliveryCommand create(final DeliveryRequestedIntegrationEvent request, final DeliveryRouteDto route,
                                         final boolean signatureRequired) {
        return new CreateDeliveryCommand(map(request.target()),
                new DeliveryOrigin(route.originDepartmentId(), route.pickupMethod(), route.originPickupPointId()),
                new DeliveryDestination(route.destinationDepartmentId(), route.deliveryMethod(),
                        route.destinationPickupPointId()),
                null, new DeliveryConditions(signatureRequired, null, null), request.userId(),
                request.requestedAt());
    }
}
