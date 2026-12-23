package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;

public class TenantShipmentServiceAdapter implements TenantShipmentServicePort {

    private final ShipmentApiService shipmentApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantShipmentServiceAdapter(final ShipmentApiService shipmentApiService,
                                          final TenantScopeExecutor tenantScopeExecutor) {
        this.shipmentApiService = shipmentApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public boolean hasAnyShipment(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, shipmentApiService::hasAnyShipment);
    }
}
