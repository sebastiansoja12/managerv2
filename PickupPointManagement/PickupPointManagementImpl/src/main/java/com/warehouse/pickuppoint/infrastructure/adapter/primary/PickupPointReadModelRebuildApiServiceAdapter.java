package com.warehouse.pickuppoint.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.pickuppoint.api.PickupPointReadModelRebuildApiService;
import com.warehouse.pickuppoint.application.port.primary.PickupPointReadModelSyncPort;

import java.time.LocalDate;

public class PickupPointReadModelRebuildApiServiceAdapter implements PickupPointReadModelRebuildApiService {

    private final PickupPointReadModelSyncPort pickupPointReadModelSyncPort;
    private final TenantContext tenantContext;

    public PickupPointReadModelRebuildApiServiceAdapter(final PickupPointReadModelSyncPort pickupPointReadModelSyncPort,
                                                        final TenantContext tenantContext) {
        this.pickupPointReadModelSyncPort = pickupPointReadModelSyncPort;
        this.tenantContext = tenantContext;
    }

    @Override
    public int rebuildReadModels(final TenantId tenantId, final LocalDate dateFrom, final LocalDate dateTo) {
        return this.tenantContext.runAs(tenantId,
                () -> this.pickupPointReadModelSyncPort.syncReadModels(dateFrom, dateTo));
    }
}
