package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.List;

public interface TenantCourierServicePort {

    List<TenantCourier> findAll(final TenantScope tenantScope);

    SupplierCode create(final TenantScope tenantScope, final CreateTenantCourierCommand command);

    int anonymizeAll(final TenantScope tenantScope);
}
