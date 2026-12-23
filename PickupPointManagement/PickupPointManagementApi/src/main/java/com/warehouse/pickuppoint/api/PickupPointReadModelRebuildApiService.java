package com.warehouse.pickuppoint.api;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.LocalDate;

public interface PickupPointReadModelRebuildApiService {

    int rebuildReadModels(final TenantId operatorId, final LocalDate dateFrom, final LocalDate dateTo);
}
