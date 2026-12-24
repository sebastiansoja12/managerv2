package com.warehouse.returning.infrastructure.adapter.secondary;

import java.util.Comparator;
import java.util.List;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.returning.application.port.secondary.TenantReturnsServicePort;
import com.warehouse.returning.domain.vo.ReturnRequestTenant;

public class TenantReturnsServiceAdapter implements TenantReturnsServicePort {

    private final TenantApiService tenantApiService;
    private final TenantConfigurationApiService tenantConfigurationApiService;
    private final TenantContext tenantContext;

    public TenantReturnsServiceAdapter(final TenantApiService tenantApiService,
                                         final TenantConfigurationApiService tenantConfigurationApiService,
                                         final TenantContext tenantContext) {
        this.tenantApiService = tenantApiService;
        this.tenantConfigurationApiService = tenantConfigurationApiService;
        this.tenantContext = tenantContext;
    }

    @Override
    public boolean acceptsReturns(final TenantId tenantId) {
        return tenantApiService.isActive(tenantId) && tenantContext.runAs(tenantId,
                () -> tenantConfigurationApiService.getCurrentFeatures().contains(Feature.RETURN_SHIPMENTS));
    }

    @Override
    public List<ReturnRequestTenant> findTenantsAcceptingReturns() {
        return tenantApiService.findActiveTenants().stream()
                .map(tenant -> new TenantId(tenant.value()))
                .filter(this::acceptsReturns)
                .map(tenantId -> new ReturnRequestTenant(tenantId,
                        tenantApiService.getById(tenantId).companyName()))
                .sorted(Comparator.comparing(ReturnRequestTenant::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
