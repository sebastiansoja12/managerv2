package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantScope;

public interface TenantShipmentServicePort {

    boolean hasAnyShipment(final TenantScope tenantScope);
}
