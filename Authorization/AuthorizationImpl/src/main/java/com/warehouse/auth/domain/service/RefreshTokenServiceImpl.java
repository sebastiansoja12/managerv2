package com.warehouse.auth.domain.service;

import com.warehouse.auth.domain.port.secondary.RefreshTokenRepository;

import java.time.LocalDateTime;

public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenServiceImpl(final RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public void delete(final LocalDateTime now) {
        refreshTokenRepository.delete(now);
    }
}
