package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.OperatorSessionApiService;
import com.warehouse.auth.application.port.primary.OperatorSessionPort;
import com.warehouse.commonassets.identificator.TenantId;

public class OperatorSessionApiServiceAdapter implements OperatorSessionApiService {

    private final OperatorSessionPort operatorSessionPort;

    public OperatorSessionApiServiceAdapter(final OperatorSessionPort operatorSessionPort) {
        this.operatorSessionPort = operatorSessionPort;
    }

    @Override
    public long countActiveSessions(final TenantId operatorId) {
        return operatorSessionPort.countActiveSessions(operatorId);
    }

    @Override
    public void revokeSessions(final TenantId operatorId) {
        operatorSessionPort.revokeSessions(operatorId);
    }
}
