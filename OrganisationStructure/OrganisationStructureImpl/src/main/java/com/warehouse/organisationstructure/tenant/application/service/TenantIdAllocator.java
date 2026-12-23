package com.warehouse.organisationstructure.tenant.application.service;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;

public class TenantIdAllocator {

    private static final long MIN_TENANT_ID = 10000L;
    private static final long MAX_TENANT_ID = 99999L;

    private final TenantRepository tenantRepository;

    public TenantIdAllocator(final TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public synchronized TenantId next() {
        long nextValue = tenantRepository.findMaxTenantIdValue()
                .map(value -> Math.max(value + 1, MIN_TENANT_ID))
                .orElse(MIN_TENANT_ID);
        while (nextValue <= MAX_TENANT_ID) {
            final TenantId tenantId = TenantId.of(nextValue);
            if (!tenantRepository.existsById(tenantId)) {
                return tenantId;
            }
            nextValue++;
        }
        throw new IllegalStateException("No available 5 digit tenant id");
    }
}
