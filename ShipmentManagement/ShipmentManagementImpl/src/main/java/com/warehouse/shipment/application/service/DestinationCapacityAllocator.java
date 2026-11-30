package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;

import java.time.Clock;
import java.time.LocalDateTime;

public class DestinationCapacityAllocator {

    private final ShipmentReadModelRepository shipmentReadModelRepository;

    private final DepartmentCapacityServicePort departmentCapacityServicePort;

    private final Clock clock;

    public DestinationCapacityAllocator(final ShipmentReadModelRepository shipmentReadModelRepository,
                                        final DepartmentCapacityServicePort departmentCapacityServicePort,
                                        final Clock clock) {
        this.shipmentReadModelRepository = shipmentReadModelRepository;
        this.departmentCapacityServicePort = departmentCapacityServicePort;
        this.clock = clock;
    }

    public DepartmentId allocate(final DepartmentId resolvedDepartmentId) {
        final LocalDateTime startOfDay = LocalDateTime.now(this.clock).toLocalDate().atStartOfDay();
        return this.departmentCapacityServicePort.allocate(resolvedDepartmentId,
                departmentId -> this.shipmentReadModelRepository.countCreatedForDestinationBetween(departmentId,
                        startOfDay, startOfDay.plusDays(1)));
    }
}
