package com.warehouse.returning.application.port.secondary;

import java.util.List;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.returning.domain.vo.ReturnRequestTenant;

public interface TenantReturnsServicePort {

    boolean acceptsReturns(final TenantId tenantId);

    List<ReturnRequestTenant> findTenantsAcceptingReturns();
}
