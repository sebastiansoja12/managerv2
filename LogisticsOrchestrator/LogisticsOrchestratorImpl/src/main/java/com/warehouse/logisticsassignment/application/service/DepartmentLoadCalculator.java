package com.warehouse.logisticsassignment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.logisticsassignment.domain.service.DepartmentCapacityBalancer;
import com.warehouse.logisticsassignment.domain.vo.DepartmentLoad;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DepartmentLoadCalculator {

    private final DepartmentWorkloadServicePort departmentWorkloadServicePort;

    private final DepartmentCapacityServicePort departmentCapacityServicePort;

    private final DepartmentCapacityBalancer departmentCapacityBalancer;

    private final Clock clock;

    public DepartmentLoadCalculator(final DepartmentWorkloadServicePort departmentWorkloadServicePort,
                                    final DepartmentCapacityServicePort departmentCapacityServicePort,
                                    final DepartmentCapacityBalancer departmentCapacityBalancer,
                                    final Clock clock) {
        this.departmentWorkloadServicePort = departmentWorkloadServicePort;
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
        return this.departmentWorkloadServicePort.countCreatedForDestination(departmentId, startOfDay,
                startOfDay.plusDays(1));
    }
}
