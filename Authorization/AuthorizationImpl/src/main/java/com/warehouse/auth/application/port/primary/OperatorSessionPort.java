package com.warehouse.auth.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorSessionPort {

    long countActiveSessions(final TenantId operatorId);

    void revokeSessions(final TenantId operatorId);
}
