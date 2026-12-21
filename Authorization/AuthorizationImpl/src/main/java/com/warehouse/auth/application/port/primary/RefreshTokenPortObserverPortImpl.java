package com.warehouse.auth.application.port.primary;

import java.time.LocalDateTime;

import com.warehouse.auth.application.service.RefreshTokenService;

public class RefreshTokenPortObserverPortImpl implements RefreshTokenPortObserverPort {

    private final RefreshTokenService refreshTokenService;

    public RefreshTokenPortObserverPortImpl(final RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public void deleteExpiredRefreshTokens() {
        this.refreshTokenService.delete(LocalDateTime.now());
    }
}
