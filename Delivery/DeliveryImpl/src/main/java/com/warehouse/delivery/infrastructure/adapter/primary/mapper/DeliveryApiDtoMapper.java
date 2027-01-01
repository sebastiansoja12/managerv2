package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryConditionsDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryStepDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.delivery.application.port.primary.command.RegisterRecipientSignatureCommand;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public class DeliveryApiDtoMapper {

    public DeliveryDto map(final DeliverySnapshot delivery) {
        return new DeliveryDto(
                delivery.deliveryId(),
                new DeliveryTargetDto(delivery.target().type(), delivery.target().id()),
                delivery.status(),
                delivery.cancelReason(),
                map(delivery.origin(), delivery.destination()),
                delivery.currentDepartmentId(),
                supplierId(delivery.carrier()),
                vehicleId(delivery.carrier()),
                map(delivery.conditions()),
                delivery.createdAt(),
                delivery.closedAt(),
                delivery.steps().stream().map(this::map).toList());
    }

    public DeliveryTarget map(final DeliveryTargetDto target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    public RegisterRecipientSignatureCommand map(final RecipientSignatureDto recipientSignature) {
        return new RegisterRecipientSignatureCommand(map(recipientSignature.target()),
                recipientSignature.signatureId(), recipientSignature.signerName(), recipientSignature.signature());
    }

    public DeliveryOrigin mapOrigin(final DeliveryRouteDto route) {
        return new DeliveryOrigin(route.originDepartmentId(), route.pickupMethod(), route.originPickupPointId());
    }

    public DeliveryDestination mapDestination(final DeliveryRouteDto route) {
        return new DeliveryDestination(route.destinationDepartmentId(), route.deliveryMethod(),
                route.destinationPickupPointId());
    }

    public DeliveryConditions map(final DeliveryConditionsDto conditions) {
        return new DeliveryConditions(conditions.signatureRequired(),
                conditions.instructions() == null ? null : new DeliveryInstruction(conditions.instructions()),
                conditions.plannedAt());
    }

    private DeliveryRouteDto map(final DeliveryOrigin origin, final DeliveryDestination destination) {
        return new DeliveryRouteDto(origin.departmentId(), origin.method(), origin.pickupPointId(),
                destination.departmentId(), destination.method(), destination.pickupPointId());
    }

    private DeliveryConditionsDto map(final DeliveryConditions conditions) {
        return new DeliveryConditionsDto(conditions.signatureRequired(),
                conditions.instructions() == null ? null : conditions.instructions().value(), conditions.plannedAt());
    }

    private DeliveryStepDto map(final DeliveryStepSnapshot step) {
        return new DeliveryStepDto(step.id(), step.stepNumber(), step.status(), step.attemptResult(),
                step.occurredAt(), supplierId(step.carrier()), step.comment());
    }

    private SupplierId supplierId(final DeliveryCarrier carrier) {
        return carrier == null ? null : carrier.supplierId();
    }

    private VehicleId vehicleId(final DeliveryCarrier carrier) {
        return carrier == null ? null : carrier.vehicleId();
    }
}
