package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.commonassets.identificator.TenantId;

public class CurrentOperatorPortImpl implements CurrentOperatorPort {

    private final AuthenticationService authenticationService;

    public CurrentOperatorPortImpl(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public TenantId getCurrentOperatorId() {
        return authenticationService.currentOperatorId();
    }
}
