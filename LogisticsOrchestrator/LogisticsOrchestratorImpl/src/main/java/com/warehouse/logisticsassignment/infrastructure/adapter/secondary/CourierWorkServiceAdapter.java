package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.CourierWorkMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CourierWorkServiceAdapter implements CourierWorkServicePort {

    private final CourierWorkApiService courierWorkApiService;

    private final CourierWorkMapper mapper;

    public CourierWorkServiceAdapter(final CourierWorkApiService courierWorkApiService,
                                     final CourierWorkMapper mapper) {
        this.courierWorkApiService = courierWorkApiService;
        this.mapper = mapper;
    }

    @Override
    public List<CourierWorkSummary> summarize(final DepartmentId departmentId, final LocalDate day) {
        return this.courierWorkApiService.findCourierWorkSummaries(departmentId, day).stream()
                .map(this.mapper::map)
                .toList();
    }

    @Override
    public DeliveryReadPage search(final CourierWorkFilter filter, final SupplierId supplierId, final int page,
                                   final int size) {
        return this.mapper.map(this.courierWorkApiService.findCourierWork(
                this.mapper.map(filter, supplierId, page, size)));
    }

    @Override
    public List<DeliveryId> reassign(final ReassignCourierWorkCommand command) {
        final Map<DeliveryId, DeliveryDto> previous = this.courierWorkApiService.findDeliveries(command.deliveryIds())
                .stream()
                .collect(Collectors.toMap(DeliveryDto::deliveryId, Function.identity(), (first, repeated) -> first));
        this.courierWorkApiService.transferToCourier(this.mapper.map(command));
        return this.courierWorkApiService.findDeliveries(command.deliveryIds()).stream()
                .filter(delivery -> hasOtherCourier(previous.get(delivery.deliveryId()), delivery))
                .map(DeliveryDto::deliveryId)
                .distinct()
                .toList();
    }

    private boolean hasOtherCourier(final DeliveryDto previous, final DeliveryDto current) {
        return !Objects.equals(previous.supplierId(), current.supplierId())
                || !Objects.equals(previous.vehicleId(), current.vehicleId());
    }
}
