package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.auth.application.port.primary.CurrentOperatorPort;
import com.warehouse.commonassets.identificator.TenantId;

public class CurrentOperatorServiceAdapter implements CurrentOperatorService {

    private final CurrentOperatorPort currentOperatorPort;

    public CurrentOperatorServiceAdapter(final CurrentOperatorPort currentOperatorPort) {
        this.currentOperatorPort = currentOperatorPort;
    }

    @Override
    public TenantId getCurrentOperatorId() {
        return currentOperatorPort.getCurrentOperatorId();
    }
}
