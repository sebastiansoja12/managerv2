package com.warehouse.supplierconfiguration.application.port.secondary;

import com.warehouse.supplierconfiguration.domain.vo.TenantBaseline;

public interface TenantBaselineServicePort {

    TenantBaseline currentBaseline();
}
