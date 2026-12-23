package com.warehouse.pickuppoint.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.pickuppoint.api.PickupPointReadModelRebuildApiService;
import com.warehouse.pickuppoint.application.port.primary.PickupPointReadModelSyncPort;

import java.time.LocalDate;

public class PickupPointReadModelRebuildApiServiceAdapter implements PickupPointReadModelRebuildApiService {

    private final PickupPointReadModelSyncPort pickupPointReadModelSyncPort;
    private final TenantContext operatorContext;

    public PickupPointReadModelRebuildApiServiceAdapter(final PickupPointReadModelSyncPort pickupPointReadModelSyncPort,
                                                        final TenantContext operatorContext) {
        this.pickupPointReadModelSyncPort = pickupPointReadModelSyncPort;
        this.operatorContext = operatorContext;
    }

    @Override
    public int rebuildReadModels(final TenantId operatorId, final LocalDate dateFrom, final LocalDate dateTo) {
        return this.operatorContext.runAs(operatorId,
                () -> this.pickupPointReadModelSyncPort.syncReadModels(dateFrom, dateTo));
    }
}
