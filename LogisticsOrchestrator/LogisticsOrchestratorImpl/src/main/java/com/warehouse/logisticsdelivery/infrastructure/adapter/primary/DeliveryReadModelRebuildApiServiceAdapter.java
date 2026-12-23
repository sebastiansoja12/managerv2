package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsdelivery.api.DeliveryReadModelRebuildApiService;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryReadModelPort;

import java.time.LocalDate;

public class DeliveryReadModelRebuildApiServiceAdapter implements DeliveryReadModelRebuildApiService {

    private final DeliveryReadModelPort deliveryReadModelPort;
    private final TenantContext operatorContext;

    public DeliveryReadModelRebuildApiServiceAdapter(final DeliveryReadModelPort deliveryReadModelPort,
                                                     final TenantContext operatorContext) {
        this.deliveryReadModelPort = deliveryReadModelPort;
        this.operatorContext = operatorContext;
    }

    @Override
    public int rebuildReadModels(final TenantId operatorId, final LocalDate dateFrom, final LocalDate dateTo) {
        return this.operatorContext.runAs(operatorId,
                () -> this.deliveryReadModelPort.syncReadModels(dateFrom, dateTo));
    }
}
