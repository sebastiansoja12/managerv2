package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.application.port.secondary.DestinationDepartmentResolverPort;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;

public class DestinationDepartmentResolver {

    private final DestinationDepartmentResolverPort destinationDepartmentResolverPort;

    private final DestinationCapacityAllocator destinationCapacityAllocator;

    public DestinationDepartmentResolver(final DestinationDepartmentResolverPort destinationDepartmentResolverPort,
                                         final DestinationCapacityAllocator destinationCapacityAllocator) {
        this.destinationDepartmentResolverPort = destinationDepartmentResolverPort;
        this.destinationCapacityAllocator = destinationCapacityAllocator;
    }

    public Result<DepartmentId, ErrorCode> resolve(final Address recipientAddress) {
        final Result<DepartmentId, ErrorCode> department =
                this.destinationDepartmentResolverPort.resolve(recipientAddress);
        if (department.isFailure() || department.getSuccess() == null) {
            return department;
        }
        return Result.success(this.destinationCapacityAllocator.allocate(department.getSuccess()));
    }
}
