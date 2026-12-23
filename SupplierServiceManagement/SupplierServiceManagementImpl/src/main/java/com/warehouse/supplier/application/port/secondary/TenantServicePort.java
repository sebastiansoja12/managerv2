package com.warehouse.supplier.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.Set;

public interface TenantServicePort {
    Set<TenantId> findActiveTenants();
}
