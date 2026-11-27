package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.shipment.application.port.secondary.Logger;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.domain.service.DepartmentCapacityBalancer;

import java.time.Clock;
import java.time.LocalDateTime;

public class DestinationCapacityAllocator {

    private final ShipmentReadModelRepository shipmentReadModelRepository;

    private final DepartmentCapacityServicePort departmentCapacityServicePort;

    private final DepartmentCapacityBalancer departmentCapacityBalancer;

    private final Clock clock;

    private final Logger logger;

    public DestinationCapacityAllocator(final ShipmentReadModelRepository shipmentReadModelRepository,
                                        final DepartmentCapacityServicePort departmentCapacityServicePort,
                                        final DepartmentCapacityBalancer departmentCapacityBalancer,
                                        final Clock clock,
                                        final Logger logger) {
        this.shipmentReadModelRepository = shipmentReadModelRepository;
        this.departmentCapacityServicePort = departmentCapacityServicePort;
        this.departmentCapacityBalancer = departmentCapacityBalancer;
        this.clock = clock;
        this.logger = logger;
    }

    public DepartmentId allocate(final DepartmentId resolvedDepartmentId) {
        final LocalDateTime startOfDay = LocalDateTime.now(this.clock).toLocalDate().atStartOfDay();
        final DepartmentId allocatedDepartmentId = this.departmentCapacityBalancer.allocate(resolvedDepartmentId,
                this.departmentCapacityServicePort.findDepartments(),
                departmentId -> this.shipmentReadModelRepository.countCreatedForDestinationBetween(departmentId,
                        startOfDay, startOfDay.plusDays(1)));
        if (!allocatedDepartmentId.equals(resolvedDepartmentId)) {
            this.logger.info("Department {} reached its daily capacity, shipment redirected to department {}",
                    resolvedDepartmentId.getValue(), allocatedDepartmentId.getValue());
        }
        return allocatedDepartmentId;
    }
}
