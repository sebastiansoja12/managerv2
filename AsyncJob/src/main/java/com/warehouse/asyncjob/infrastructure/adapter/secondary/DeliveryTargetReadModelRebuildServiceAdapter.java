package com.warehouse.asyncjob.infrastructure.adapter.secondary;

import com.warehouse.asyncjob.application.port.secondary.ReadModelRebuildServicePort;
import com.warehouse.asyncjob.domain.enumeration.ReadModelType;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.api.DeliveryReadModelRebuildApiService;

import java.time.LocalDate;

public class DeliveryTargetReadModelRebuildServiceAdapter implements ReadModelRebuildServicePort {

    private final DeliveryReadModelRebuildApiService rebuildApiService;

    public DeliveryTargetReadModelRebuildServiceAdapter(final DeliveryReadModelRebuildApiService rebuildApiService) {
        this.rebuildApiService = rebuildApiService;
    }

    @Override
    public ReadModelType type() {
        return ReadModelType.DELIVERY;
    }

    @Override
    public void rebuild(final TenantId tenantId, final LocalDate dateFrom, final LocalDate dateTo) {
        this.rebuildApiService.rebuildReadModels(tenantId, dateFrom, dateTo);
    }
}
