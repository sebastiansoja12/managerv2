package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.application.port.secondary.DestinationDepartmentResolverPort;
import com.warehouse.shipment.domain.vo.Address;

import java.util.Optional;

public class DestinationDepartmentResolver {

    private final DestinationDepartmentResolverPort destinationDepartmentResolverPort;

    private final DestinationCapacityAllocator destinationCapacityAllocator;

    public DestinationDepartmentResolver(final DestinationDepartmentResolverPort destinationDepartmentResolverPort,
                                         final DestinationCapacityAllocator destinationCapacityAllocator) {
        this.destinationDepartmentResolverPort = destinationDepartmentResolverPort;
        this.destinationCapacityAllocator = destinationCapacityAllocator;
    }

    public Optional<DepartmentId> resolve(final Address recipientAddress) {
        return this.destinationDepartmentResolverPort.resolve(recipientAddress)
                .map(this.destinationCapacityAllocator::allocate);
    }
}
