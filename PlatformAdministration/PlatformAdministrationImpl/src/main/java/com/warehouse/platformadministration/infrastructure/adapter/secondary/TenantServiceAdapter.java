package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.Optional;

public class TenantServiceAdapter implements TenantServicePort {

    private final TenantApiService tenantApiService;

    public TenantServiceAdapter(final TenantApiService tenantApiService) {
        this.tenantApiService = tenantApiService;
    }

    @Override
    public Optional<TenantScope> findScope(final TenantId tenantId) {
        if (!tenantApiService.exists(tenantId)) {
            return Optional.empty();
        }
        return Optional.of(tenantApiService.getById(tenantId))
                .map(tenant -> new TenantScope(tenantId, tenant.registeringUserId()));
    }

    @Override
    public Optional<TenantProfile> findProfile(final TenantId tenantId) {
        if (!tenantApiService.exists(tenantId)) {
            return Optional.empty();
        }
        return Optional.of(tenantApiService.getById(tenantId))
                .map(tenant -> new TenantProfile(tenantId, tenant.companyName(),
                        tenant.taxId() != null ? tenant.taxId().value() : null, tenant.contactEmail(),
                        tenant.contactPhone(), tenant.contractStartDate(), tenant.contractEndDate(),
                        tenant.foundedDate(), tenant.status() != null ? tenant.status().name() : null,
                        tenant.createdAt()));
    }
}
