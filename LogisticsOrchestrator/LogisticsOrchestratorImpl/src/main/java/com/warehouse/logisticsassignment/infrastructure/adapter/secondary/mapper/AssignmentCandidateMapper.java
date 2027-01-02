package com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.dto.AssignmentPositionDto;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;

public class AssignmentCandidateMapper {

    public AwaitingCourierQueryDto map(final AwaitingCourierQuery query) {
        return new AwaitingCourierQueryDto(query.destinationDepartmentId(), query.dateField(),
                query.range().fromInclusive(), query.range().toExclusive(),
                query.after() == null ? null
                        : new AssignmentPositionDto(query.after().eventTime(), query.after().deliveryId()),
                query.limit());
    }

    public AssignmentCandidate map(final AwaitingCourierDeliveryDto delivery) {
        final boolean shipment = delivery.target().type() == DeliveryTargetType.SHIPMENT;
        return new AssignmentCandidate(delivery.deliveryId(),
                shipment ? new ShipmentId(Long.valueOf(delivery.target().id())) : null, delivery.version(),
                delivery.inDestinationDepartment(), shipment && delivery.awaitingCourier(),
                new DeliveryAssignmentCursor(delivery.position().eventTime(), delivery.position().deliveryId()));
    }

    public CourierAssignmentDto map(final AssignmentCandidate candidate, final Courier courier) {
        return new CourierAssignmentDto(candidate.deliveryId(), candidate.version(), courier.supplierId(),
                courier.vehicleId());
    }
}
