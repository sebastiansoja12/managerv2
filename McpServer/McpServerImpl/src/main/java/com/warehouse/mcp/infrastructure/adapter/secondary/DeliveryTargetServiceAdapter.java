package com.warehouse.mcp.infrastructure.adapter.secondary;

import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryStepDto;
import com.warehouse.mcp.application.port.secondary.DeliveryServicePort;
import com.warehouse.mcp.domain.exception.McpInvalidRequestException;
import com.warehouse.mcp.domain.vo.DeliveryConditions;
import com.warehouse.mcp.domain.vo.DeliveryDetails;
import com.warehouse.mcp.domain.vo.DeliveryRoute;
import com.warehouse.mcp.infrastructure.adapter.secondary.mapper.DeliveryTargetDetailsMapper;

public class DeliveryTargetServiceAdapter implements DeliveryServicePort {

    private final DeliveryApiService deliveryApiService;
    private final McpDeliveryApiService mcpDeliveryApiService;
    private final DeliveryTargetDetailsMapper mapper;

    public DeliveryTargetServiceAdapter(final DeliveryApiService deliveryApiService,
                                        final McpDeliveryApiService mcpDeliveryApiService,
                                        final DeliveryTargetDetailsMapper mapper) {
        this.deliveryApiService = deliveryApiService;
        this.mcpDeliveryApiService = mcpDeliveryApiService;
        this.mapper = mapper;
    }

    @Override
    public List<DeliveryDetails> findDeliveries(final DepartmentId departmentId, final SupplierId supplierId,
                                                final int limit) {
        return this.mcpDeliveryApiService.findDeliveries(departmentId, supplierId, 0, limit).stream()
                .map(this.mapper::map)
                .toList();
    }

    @Override
    public DeliveryDetails findDelivery(final DeliveryId deliveryId) {
        return this.mapper.map(this.mcpDeliveryApiService.getDelivery(deliveryId));
    }

    @Override
    public DeliveryDetails findDeliveryByShipment(final ShipmentId shipmentId) {
        return this.mapper.map(this.deliveryApiService.getLatestDelivery(this.mapper.mapTarget(shipmentId)));
    }

    @Override
    public DeliveryDetails assignCourier(final DeliveryId deliveryId, final SupplierId supplierId,
                                         final VehicleId vehicleId) {
        this.mcpDeliveryApiService.assignCourier(deliveryId, supplierId, vehicleId);
        return findDelivery(deliveryId);
    }

    @Override
    public DeliveryDetails unassignCourier(final DeliveryId deliveryId) {
        this.mcpDeliveryApiService.unassignCourier(deliveryId);
        return findDelivery(deliveryId);
    }

    @Override
    public DeliveryDetails changeRoute(final DeliveryId deliveryId, final DeliveryRoute route) {
        final DeliveryDto delivery = this.mcpDeliveryApiService.getDelivery(deliveryId);
        this.mcpDeliveryApiService.changePlan(deliveryId, this.mapper.mapPlan(delivery, route));
        return findDelivery(deliveryId);
    }

    @Override
    public DeliveryDetails changeConditions(final DeliveryId deliveryId, final DeliveryConditions conditions) {
        final DeliveryDto delivery = this.mcpDeliveryApiService.getDelivery(deliveryId);
        this.mcpDeliveryApiService.changePlan(deliveryId, this.mapper.mapPlan(delivery, conditions));
        return findDelivery(deliveryId);
    }

    @Override
    public DeliveryDetails commentStep(final DeliveryId deliveryId, final int stepNumber, final String comment) {
        this.mcpDeliveryApiService.changeStepComment(deliveryId, stepId(deliveryId, stepNumber), comment);
        return findDelivery(deliveryId);
    }

    @Override
    public DeliveryDetails correctStepStatus(final DeliveryId deliveryId, final int stepNumber,
                                             final String deliveryStatus) {
        final DeliveryAttemptResult result = this.mapper.mapAttemptResult(deliveryStatus);
        this.mcpDeliveryApiService.correctAttemptResult(deliveryId, stepId(deliveryId, stepNumber), result);
        return findDelivery(deliveryId);
    }

    @Override
    public void cancel(final DeliveryId deliveryId) {
        this.mcpDeliveryApiService.cancelDelivery(deliveryId);
    }

    private DeliveryStepId stepId(final DeliveryId deliveryId, final int stepNumber) {
        return this.mcpDeliveryApiService.getDelivery(deliveryId).steps().stream()
                .filter(step -> step.stepNumber() == stepNumber)
                .map(DeliveryStepDto::stepId)
                .findFirst()
                .orElseThrow(() -> new McpInvalidRequestException("Delivery has no step " + stepNumber));
    }
}
