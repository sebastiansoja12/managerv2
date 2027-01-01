package com.warehouse.delivery.infrastructure.adapter.primary;

import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryPlanDto;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;

public class McpDeliveryApiServiceAdapter implements McpDeliveryApiService {

    private final DeliveryPort deliveryPort;
    private final DeliveryApiDtoMapper mapper;

    public McpDeliveryApiServiceAdapter(final DeliveryPort deliveryPort, final DeliveryApiDtoMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.mapper = mapper;
    }

    @Override
    public DeliveryDto getDelivery(final DeliveryId deliveryId) {
        return this.mapper.map(this.deliveryPort.findDelivery(deliveryId));
    }

    @Override
    public List<DeliveryDto> findDeliveries(final DepartmentId departmentId, final SupplierId supplierId,
                                            final int offset, final int limit) {
        return this.deliveryPort.findDeliveries(departmentId, supplierId, offset, limit).stream()
                .map(this.mapper::map)
                .toList();
    }

    @Override
    public void assignCourier(final DeliveryId deliveryId, final SupplierId supplierId, final VehicleId vehicleId) {
        this.deliveryPort.assignCourier(deliveryId, new DeliveryCarrier(supplierId, vehicleId));
    }

    @Override
    public void unassignCourier(final DeliveryId deliveryId) {
        this.deliveryPort.unassignCourier(deliveryId);
    }

    @Override
    public void changePlan(final DeliveryId deliveryId, final DeliveryPlanDto plan) {
        this.deliveryPort.changePlan(deliveryId, this.mapper.mapOrigin(plan.route()),
                this.mapper.mapDestination(plan.route()), this.mapper.map(plan.conditions()));
    }

    @Override
    public void changeStepComment(final DeliveryId deliveryId, final DeliveryStepId stepId, final String comment) {
        this.deliveryPort.changeStepComment(deliveryId, stepId, comment);
    }

    @Override
    public void correctAttemptResult(final DeliveryId deliveryId, final DeliveryStepId stepId,
                                     final DeliveryAttemptResult result) {
        this.deliveryPort.correctAttemptResult(deliveryId, stepId, result);
    }

    @Override
    public void cancelDelivery(final DeliveryId deliveryId) {
        this.deliveryPort.notifyCanceledManually(deliveryId);
    }
}
