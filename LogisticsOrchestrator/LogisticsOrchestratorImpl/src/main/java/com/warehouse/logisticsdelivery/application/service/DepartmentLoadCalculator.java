package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.logisticsdelivery.domain.service.DepartmentCapacityBalancer;
import com.warehouse.logisticsdelivery.domain.vo.DepartmentLoad;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DepartmentLoadCalculator {

    private final DeliveryRepository deliveryRepository;

    private final DepartmentCapacityServicePort departmentCapacityServicePort;

    private final DepartmentCapacityBalancer departmentCapacityBalancer;

    private final Clock clock;

    public DepartmentLoadCalculator(final DeliveryRepository deliveryRepository,
                                    final DepartmentCapacityServicePort departmentCapacityServicePort,
                                    final DepartmentCapacityBalancer departmentCapacityBalancer,
                                    final Clock clock) {
        this.deliveryRepository = deliveryRepository;
        this.departmentCapacityServicePort = departmentCapacityServicePort;
        this.departmentCapacityBalancer = departmentCapacityBalancer;
        this.clock = clock;
    }

    public List<DepartmentLoad> loads() {
        return this.departmentCapacityServicePort.findDepartments().stream()
                .map(department -> this.departmentCapacityBalancer.load(department,
                        deliveriesToday(department.departmentId())))
                .toList();
    }

    private long deliveriesToday(final DepartmentId departmentId) {
        final LocalDateTime startOfDay = LocalDate.now(this.clock).atStartOfDay();
        return this.deliveryRepository.countCreatedForDestinationBetween(departmentId, startOfDay,
                startOfDay.plusDays(1));
    }
}
