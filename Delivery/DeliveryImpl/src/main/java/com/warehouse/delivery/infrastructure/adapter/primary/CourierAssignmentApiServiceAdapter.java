package com.warehouse.delivery.infrastructure.adapter.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.delivery.application.port.primary.CourierAssignmentPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierAssignmentDtoMapper;

public class CourierAssignmentApiServiceAdapter implements CourierAssignmentApiService {

    private final CourierAssignmentPort courierAssignmentPort;
    private final CourierAssignmentDtoMapper mapper;

    public CourierAssignmentApiServiceAdapter(final CourierAssignmentPort courierAssignmentPort,
                                              final CourierAssignmentDtoMapper mapper) {
        this.courierAssignmentPort = courierAssignmentPort;
        this.mapper = mapper;
    }

    @Override
    public List<AwaitingCourierDeliveryDto> findAwaitingCourier(final AwaitingCourierQueryDto query) {
        return this.courierAssignmentPort.findAwaitingCourier(this.mapper.map(query)).stream()
                .map(this.mapper::map)
                .toList();
    }

    @Override
    public void assignAwaitingCourier(final CourierAssignmentDto assignment) {
        this.courierAssignmentPort.assignAwaitingCourier(this.mapper.map(assignment));
    }

    @Override
    public long countActiveDeliveries(final SupplierId supplierId) {
        return this.courierAssignmentPort.countActiveDeliveries(supplierId);
    }
}
