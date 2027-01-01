package com.warehouse.mcp.infrastructure.adapter.secondary.mapper;

import java.util.UUID;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.dto.DeliveryConditionsDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryPlanDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryStepDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.mcp.domain.exception.McpInvalidRequestException;
import com.warehouse.mcp.domain.vo.DeliveryConditions;
import com.warehouse.mcp.domain.vo.DeliveryDetails;
import com.warehouse.mcp.domain.vo.DeliveryRoute;
import com.warehouse.mcp.domain.vo.DeliveryStep;

public class DeliveryTargetDetailsMapper {

    private static final String OUTBOUND = "OUTBOUND";
    private static final String DEPOT = "DEPOT";
    private static final String DELIVERY = "DELIVERY";
    private static final String DELIVERED = "DELIVERED";
    private static final String UNAVAILABLE = "UNAVAILABLE";
    private static final String REJECTED = "REJECTED";
    private static final String UNKNOWN = "UNKNOWN";

    public DeliveryDetails map(final DeliveryDto delivery) {
        final DeliveryRouteDto route = delivery.route();
        final DeliveryConditionsDto conditions = delivery.conditions();
        return new DeliveryDetails(delivery.deliveryId(), shipmentId(delivery.target()), OUTBOUND,
                deliveryStatus(delivery), lifecycleStatus(delivery.status()), route.originDepartmentId(),
                route.destinationDepartmentId(), route.pickupMethod() == null ? null : route.pickupMethod().name(),
                route.deliveryMethod().name(), value(route.originPickupPointId()),
                value(route.destinationPickupPointId()), delivery.supplierId(), delivery.vehicleId(),
                conditions.signatureRequired(), conditions.instructions(), delivery.createdAt(),
                conditions.plannedAt(), delivery.status() == DeliveryStatus.CLOSED ? delivery.closedAt() : null,
                delivery.steps().stream().map(this::map).toList());
    }

    public DeliveryPlanDto mapPlan(final DeliveryDto delivery, final DeliveryRoute route) {
        return new DeliveryPlanDto(new DeliveryRouteDto(route.originDepartmentId(),
                route.pickupMethod() == null ? null : PickupMethod.valueOf(route.pickupMethod()),
                pickupPointId(route.pickupPointId()), route.destinationDepartmentId(),
                delivery.route().deliveryMethod(), pickupPointId(route.deliveryPickupPointId())),
                delivery.conditions());
    }

    public DeliveryPlanDto mapPlan(final DeliveryDto delivery, final DeliveryConditions conditions) {
        final DeliveryRouteDto route = delivery.route();
        return new DeliveryPlanDto(new DeliveryRouteDto(route.originDepartmentId(), route.pickupMethod(),
                route.originPickupPointId(), route.destinationDepartmentId(),
                DeliveryMethod.valueOf(conditions.method()), route.destinationPickupPointId()),
                new DeliveryConditionsDto(conditions.signatureRequired(), conditions.instructions(),
                        conditions.plannedAt()));
    }

    public DeliveryTargetDto mapTarget(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }

    public DeliveryAttemptResult mapAttemptResult(final String deliveryStatus) {
        return switch (deliveryStatus) {
            case UNAVAILABLE -> DeliveryAttemptResult.RECIPIENT_UNAVAILABLE;
            case REJECTED -> DeliveryAttemptResult.REJECTED;
            default -> throw new McpInvalidRequestException(
                    "Step status can only be corrected to UNAVAILABLE or REJECTED");
        };
    }

    private DeliveryStep map(final DeliveryStepDto step) {
        return new DeliveryStep(step.stepNumber(), step.occurredAt(), outcome(step), deliveryStatus(step),
                step.supplierId(), step.comment(),
                step.attemptResult() == null ? null : step.attemptResult().name());
    }

    private ShipmentId shipmentId(final DeliveryTargetDto target) {
        return target.type() == DeliveryTargetType.SHIPMENT ? new ShipmentId(Long.valueOf(target.id())) : null;
    }

    private String lifecycleStatus(final DeliveryStatus status) {
        return switch (status) {
            case CREATED -> "CREATED";
            case IN_PROGRESS -> "MODIFIED";
            case CLOSED -> "COMPLETED";
            case CANCELED -> "CANCELED";
        };
    }

    private String deliveryStatus(final DeliveryDto delivery) {
        return switch (delivery.status()) {
            case CREATED -> DEPOT;
            case CLOSED -> DELIVERED;
            case IN_PROGRESS, CANCELED -> deliveryStatus(delivery.steps().getLast());
        };
    }

    private String deliveryStatus(final DeliveryStepDto step) {
        return switch (step.status()) {
            case CREATED, COLLECTED, ACCEPTED -> DEPOT;
            case OUT_FOR_DELIVERY -> DELIVERY;
            case ATTEMPT_FAILED -> step.attemptResult() == DeliveryAttemptResult.REJECTED ? REJECTED : UNAVAILABLE;
            case DELIVERED -> DELIVERED;
            case UNKNOWN -> UNKNOWN;
        };
    }

    private String outcome(final DeliveryStepDto step) {
        return switch (step.status()) {
            case DELIVERED -> "SUCCEEDED";
            case ATTEMPT_FAILED -> "FAILED";
            case CREATED, COLLECTED, ACCEPTED, OUT_FOR_DELIVERY, UNKNOWN -> "IN_PROGRESS";
        };
    }

    private String value(final PickupPointId pickupPointId) {
        return pickupPointId == null ? null : pickupPointId.value().toString();
    }

    private PickupPointId pickupPointId(final String value) {
        return value == null || value.isBlank() ? null : new PickupPointId(UUID.fromString(value));
    }
}
