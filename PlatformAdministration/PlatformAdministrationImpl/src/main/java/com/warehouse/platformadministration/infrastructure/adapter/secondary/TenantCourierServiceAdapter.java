package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.dto.SupplierCodeDto;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.TenantDirectoryServiceMapper;

import java.util.List;

public class TenantCourierServiceAdapter implements TenantCourierServicePort {

    private final SupplierApiService supplierApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantCourierServiceAdapter(final SupplierApiService supplierApiService,
                                         final TenantScopeExecutor tenantScopeExecutor) {
        this.supplierApiService = supplierApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public List<TenantCourier> findAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, () -> supplierApiService.findAll()
                .stream()
                .map(TenantDirectoryServiceMapper::toTenantCourier)
                .toList());
    }

    @Override
    public SupplierCode create(final TenantScope tenantScope, final CreateTenantCourierCommand command) {
        final SupplierCodeDto supplierCode = tenantScopeExecutor.execute(tenantScope,
                () -> supplierApiService.create(TenantDirectoryServiceMapper.toCreateSupplierApiRequest(command)));
        return new SupplierCode(supplierCode.value());
    }

    @Override
    public int anonymizeAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, supplierApiService::anonymizeAll);
    }
}
