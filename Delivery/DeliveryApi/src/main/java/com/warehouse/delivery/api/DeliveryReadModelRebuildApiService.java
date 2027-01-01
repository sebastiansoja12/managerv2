package com.warehouse.delivery.api;

import java.time.LocalDate;

import com.warehouse.commonassets.identificator.TenantId;

public interface DeliveryReadModelRebuildApiService {

    int rebuildReadModels(final TenantId tenantId, final LocalDate dateFrom, final LocalDate dateTo);
}
