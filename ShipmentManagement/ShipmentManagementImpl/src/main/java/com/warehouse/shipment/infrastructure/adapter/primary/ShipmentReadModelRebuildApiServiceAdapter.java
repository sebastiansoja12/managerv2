package com.warehouse.shipment.infrastructure.adapter.primary;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.shipment.application.port.primary.ShipmentReadModelSyncPort;
import com.warehouse.shipment.infrastructure.ShipmentReadModelRebuildApiService;

@Service
public class ShipmentReadModelRebuildApiServiceAdapter implements ShipmentReadModelRebuildApiService {

    private final ShipmentReadModelSyncPort syncPort;
    private final TenantContext tenantContext;

    public ShipmentReadModelRebuildApiServiceAdapter(final ShipmentReadModelSyncPort syncPort,
                                                     final TenantContext tenantContext) {
        this.syncPort = syncPort;
        this.tenantContext = tenantContext;
    }

    @Override
    public int rebuildReadModels(final TenantId tenantId,
                                 final LocalDate dateFrom,
                                 final LocalDate dateTo) {
        return this.tenantContext.runAs(tenantId, () -> this.syncPort.syncReadModels(dateFrom, dateTo));
    }
}
