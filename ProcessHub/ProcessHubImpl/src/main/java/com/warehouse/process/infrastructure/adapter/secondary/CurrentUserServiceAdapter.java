package com.warehouse.process.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;

public class CurrentUserServiceAdapter implements CurrentUserServicePort {

    private static final String SUPPLIER_ROLE = "SUPPLIER";

    private final CurrentUserApiService currentUserApiService;

    public CurrentUserServiceAdapter(final CurrentUserApiService currentUserApiService) {
        this.currentUserApiService = currentUserApiService;
    }

    @Override
    public UserId getCurrentUserId() {
        return currentUserApiService.getCurrentUserId();
    }

    @Override
    public Optional<UserId> findCurrentSupplierId() {
        return Optional.of(currentUserApiService.getCurrentUserRole())
                .filter(SUPPLIER_ROLE::equals)
                .map(role -> currentUserApiService.getCurrentUserId());
    }
}
