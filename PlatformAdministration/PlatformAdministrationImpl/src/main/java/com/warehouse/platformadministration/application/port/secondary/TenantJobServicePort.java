package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;

public interface TenantJobServicePort {

    TenantJobType jobType();

    TenantJobRun run(final TenantId tenantId);
}
