package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsdelivery.application.service.DepartmentDeliveryTransferrer;

import java.time.LocalDateTime;

public class OldDepartmentWorkloadServiceAdapter implements DepartmentWorkloadServicePort {

    private final DeliveryRepository deliveryRepository;

    private final DepartmentDeliveryTransferrer departmentDeliveryTransferrer;

    public OldDepartmentWorkloadServiceAdapter(final DeliveryRepository deliveryRepository,
                                               final DepartmentDeliveryTransferrer departmentDeliveryTransferrer) {
        this.deliveryRepository = deliveryRepository;
        this.departmentDeliveryTransferrer = departmentDeliveryTransferrer;
    }

    @Override
    public long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive) {
        return this.deliveryRepository.countCreatedForDestinationBetween(departmentId, createdFromInclusive,
                createdToExclusive);
    }

    @Override
    public long countActiveDeliveries(final DepartmentId departmentId) {
        return this.deliveryRepository.countActiveByDepartment(departmentId);
    }

    @Override
    public void transferActiveDeliveries(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        this.departmentDeliveryTransferrer.transfer(sourceDepartmentId, targetDepartmentId);
    }
}
