package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorSessionServicePort {

    long countActiveSessions(final TenantId operatorId);

    void revokeSessions(final TenantId operatorId);
}
