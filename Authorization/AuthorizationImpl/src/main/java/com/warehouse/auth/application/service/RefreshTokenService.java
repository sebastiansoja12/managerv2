package com.warehouse.auth.application.service;

import java.time.LocalDateTime;

public interface RefreshTokenService {
    void delete(LocalDateTime now);
}
