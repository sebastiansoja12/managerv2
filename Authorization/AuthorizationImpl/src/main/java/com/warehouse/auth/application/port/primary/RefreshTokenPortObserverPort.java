package com.warehouse.auth.application.port.primary;

public interface RefreshTokenPortObserverPort {
    void deleteExpiredRefreshTokens();
}
