package com.warehouse.auth;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorSessionApiService {

    long countActiveSessions(final TenantId operatorId);

    void revokeSessions(final TenantId operatorId);
}
