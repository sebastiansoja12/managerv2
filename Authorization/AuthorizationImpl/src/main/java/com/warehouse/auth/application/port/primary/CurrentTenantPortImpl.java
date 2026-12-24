package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.commonassets.identificator.TenantId;

public class CurrentTenantPortImpl implements CurrentTenantPort {

    private final AuthenticationService authenticationService;

    public CurrentTenantPortImpl(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public TenantId getCurrentTenantId() {
        return authenticationService.currentTenantId();
    }
}
