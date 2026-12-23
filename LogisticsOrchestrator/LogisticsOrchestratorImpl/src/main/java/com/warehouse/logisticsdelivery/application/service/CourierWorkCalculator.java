package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class CourierWorkCalculator {

    private final DeliveryReadModelRepository deliveryReadModelRepository;

    public CourierWorkCalculator(final DeliveryReadModelRepository deliveryReadModelRepository) {
        this.deliveryReadModelRepository = deliveryReadModelRepository;
    }

    public List<CourierWorkSummary> summarize(final DepartmentId departmentId, final LocalDate day) {
        final Map<Optional<SupplierId>, Long> toDo = count(departmentId, CourierWorkState.TO_DO, day);
        final Map<Optional<SupplierId>, Long> failed = count(departmentId, CourierWorkState.FAILED, day);
        final Map<Optional<SupplierId>, Long> completed = count(departmentId, CourierWorkState.COMPLETED, day);
        final Set<Optional<SupplierId>> couriers = new LinkedHashSet<>(toDo.keySet());
        couriers.addAll(failed.keySet());
        couriers.addAll(completed.keySet());
        return couriers.stream()
                .map(courier -> new CourierWorkSummary(courier.orElse(null), toDo.getOrDefault(courier, 0L),
                        failed.getOrDefault(courier, 0L), completed.getOrDefault(courier, 0L)))
                .toList();
    }

    private Map<Optional<SupplierId>, Long> count(final DepartmentId departmentId, final CourierWorkState state,
                                                  final LocalDate day) {
        return this.deliveryReadModelRepository.findCourierWork(new CourierWorkFilter(departmentId, state, day))
                .stream()
                .collect(Collectors.groupingBy(item -> Optional.ofNullable(item.supplierId()),
                        Collectors.counting()));
    }
}
