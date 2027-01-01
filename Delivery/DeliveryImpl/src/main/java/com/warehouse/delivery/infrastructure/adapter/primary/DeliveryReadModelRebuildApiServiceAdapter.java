package com.warehouse.delivery.infrastructure.adapter.primary;

import java.time.LocalDate;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.api.DeliveryReadModelRebuildApiService;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;

public class DeliveryReadModelRebuildApiServiceAdapter implements DeliveryReadModelRebuildApiService {

    private final DeliveryReadModelPort deliveryReadModelPort;
    private final TenantContext tenantContext;

    public DeliveryReadModelRebuildApiServiceAdapter(final DeliveryReadModelPort deliveryReadModelPort,
                                                     final TenantContext tenantContext) {
        this.deliveryReadModelPort = deliveryReadModelPort;
        this.tenantContext = tenantContext;
    }

    @Override
    public int rebuildReadModels(final TenantId tenantId, final LocalDate dateFrom, final LocalDate dateTo) {
        return this.tenantContext.runAs(tenantId,
                () -> this.deliveryReadModelPort.syncReadModels(dateFrom, dateTo));
    }
}
