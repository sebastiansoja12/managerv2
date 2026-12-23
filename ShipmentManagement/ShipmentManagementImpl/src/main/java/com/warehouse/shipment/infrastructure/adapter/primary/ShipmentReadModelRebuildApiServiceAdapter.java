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
    private final TenantContext operatorContext;

    public ShipmentReadModelRebuildApiServiceAdapter(final ShipmentReadModelSyncPort syncPort,
                                                     final TenantContext operatorContext) {
        this.syncPort = syncPort;
        this.operatorContext = operatorContext;
    }

    @Override
    public int rebuildReadModels(final TenantId operatorId,
                                 final LocalDate dateFrom,
                                 final LocalDate dateTo) {
        return this.operatorContext.runAs(operatorId, () -> this.syncPort.syncReadModels(dateFrom, dateTo));
    }
}
