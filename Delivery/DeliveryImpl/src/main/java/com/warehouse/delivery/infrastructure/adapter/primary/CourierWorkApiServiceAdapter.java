package com.warehouse.delivery.infrastructure.adapter.primary;

import java.time.LocalDate;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.application.port.primary.CourierWorkPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierWorkDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;

public class CourierWorkApiServiceAdapter implements CourierWorkApiService {

    private final CourierWorkPort courierWorkPort;
    private final CourierWorkDtoMapper courierWorkMapper;
    private final DeliveryApiDtoMapper deliveryMapper;

    public CourierWorkApiServiceAdapter(final CourierWorkPort courierWorkPort,
                                        final CourierWorkDtoMapper courierWorkMapper,
                                        final DeliveryApiDtoMapper deliveryMapper) {
        this.courierWorkPort = courierWorkPort;
        this.courierWorkMapper = courierWorkMapper;
        this.deliveryMapper = deliveryMapper;
    }

    @Override
    public List<CourierWorkSummaryDto> findCourierWorkSummaries(final DepartmentId departmentId,
                                                                final LocalDate day) {
        return this.courierWorkPort.findCourierWorkSummaries(departmentId, day).stream()
                .map(this.courierWorkMapper::map)
                .toList();
    }

    @Override
    public CourierWorkPageDto findCourierWork(final CourierWorkQueryDto query) {
        return this.courierWorkMapper.map(this.courierWorkPort.findCourierWork(this.courierWorkMapper.map(query)));
    }

    @Override
    public List<DeliveryDto> findDeliveries(final List<DeliveryId> deliveryIds) {
        return this.courierWorkPort.findDeliveries(deliveryIds).stream()
                .map(this.deliveryMapper::map)
                .toList();
    }

    @Override
    public void transferToCourier(final CourierTransferDto transfer) {
        this.courierWorkPort.transferToCourier(this.courierWorkMapper.map(transfer));
    }
}
