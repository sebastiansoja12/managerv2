package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.delivery.api.dto.AssignmentPositionDto;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.application.port.primary.command.AssignAwaitingCourierCommand;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryTimeRange;

public class CourierAssignmentDtoMapper {

    public AwaitingCourierQuery map(final AwaitingCourierQueryDto query) {
        return new AwaitingCourierQuery(query.destinationDepartmentId(), query.dateField(),
                new DeliveryTimeRange(query.fromInclusive(), query.toExclusive()),
                query.after() == null ? null
                        : new DeliveryAssignmentCursor(query.after().eventTime(), query.after().deliveryId()),
                query.limit());
    }

    public AssignAwaitingCourierCommand map(final CourierAssignmentDto assignment) {
        return new AssignAwaitingCourierCommand(assignment.deliveryId(), assignment.version(),
                new DeliveryCarrier(assignment.supplierId(), assignment.vehicleId()));
    }

    public AwaitingCourierDeliveryDto map(final AwaitingCourierDelivery delivery) {
        return new AwaitingCourierDeliveryDto(delivery.deliveryId(),
                new DeliveryTargetDto(delivery.target().type(), delivery.target().id()), delivery.version(),
                delivery.inDestinationDepartment(), delivery.awaitingCourier(),
                new AssignmentPositionDto(delivery.position().eventTime(), delivery.position().deliveryId()));
    }
}
