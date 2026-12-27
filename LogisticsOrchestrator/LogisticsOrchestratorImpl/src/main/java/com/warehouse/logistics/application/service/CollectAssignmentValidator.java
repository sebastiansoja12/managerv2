package com.warehouse.logistics.application.service;

import com.warehouse.commonassets.helper.Result;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.logistics.domain.enumeration.CollectFailureReason;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

public class CollectAssignmentValidator {

    private final DeliveryServicePort deliveryServicePort;

    private final SupplierServicePort supplierServicePort;

    private final TenantConfigurationServicePort tenantConfigurationServicePort;

    public CollectAssignmentValidator(final DeliveryServicePort deliveryServicePort,
                                      final SupplierServicePort supplierServicePort,
                                      final TenantConfigurationServicePort tenantConfigurationServicePort) {
        this.deliveryServicePort = deliveryServicePort;
        this.supplierServicePort = supplierServicePort;
        this.tenantConfigurationServicePort = tenantConfigurationServicePort;
    }

    public Result<CollectDetail, CollectFailureReason> validate(final CollectDetail collectDetail,
                                                                final SupplierAssignment collectingCourier) {
        final boolean collectionRefused = this.deliveryServicePort
                .findAssignedCourier(collectDetail.trackingNumber())
                .filter(assignedCourierId -> !assignedCourierId.equals(collectingCourier.supplierId()))
                .filter(this::refusesCollectionByAnotherCourier)
                .isPresent();
        if (collectionRefused) {
            return Result.failure(CollectFailureReason.ASSIGNED_TO_ANOTHER_COURIER);
        }
        return Result.success(collectDetail);
    }

    private boolean refusesCollectionByAnotherCourier(final SupplierId assignedCourierId) {
        return !this.tenantConfigurationServicePort.allowsCollectingShipmentsOfAnotherCourier()
                || !this.supplierServicePort.allowsCollectionByAnotherCourier(assignedCourierId);
    }
}
