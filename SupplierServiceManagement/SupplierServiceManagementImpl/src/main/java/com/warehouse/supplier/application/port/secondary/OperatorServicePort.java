package com.warehouse.supplier.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.Set;

public interface OperatorServicePort {
    Set<TenantId> findActiveOperators();
}
