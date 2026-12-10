package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.logistics.application.port.secondary.CurrentUserServicePort;
import com.warehouse.commonassets.enumeration.TerminalUserRole;

public class CurrentUserServiceAdapter implements CurrentUserServicePort {

    private final CurrentUserApiService currentUserApiService;

    public CurrentUserServiceAdapter(final CurrentUserApiService currentUserApiService) {
        this.currentUserApiService = currentUserApiService;
    }

    @Override
    public TerminalUserRole currentTerminalUserRole() {
        return TerminalUserRole.of(currentUserApiService.getCurrentUserRole());
    }
}
