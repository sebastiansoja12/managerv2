package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.OperatorAccess;

public interface OperatorAccessPort {

    OperatorAccess findAccess(final TenantId operatorId);

    void revokeSessions(final TenantId operatorId);
}
