package com.warehouse.shipment.infrastructure;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.LocalDate;

public interface ShipmentReadModelRebuildApiService {

    int rebuildReadModels(final TenantId tenantId, final LocalDate dateFrom, final LocalDate dateTo);
}
