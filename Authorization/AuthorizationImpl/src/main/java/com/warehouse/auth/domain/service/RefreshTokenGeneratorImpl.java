package com.warehouse.auth.domain.service;

import java.security.SecureRandom;
import java.util.Base64;

import com.warehouse.auth.domain.model.OrganizationUser;

public class RefreshTokenGeneratorImpl implements RefreshTokenGenerator {

    private static final int TOKEN_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateToken(final OrganizationUser user) {
        final byte[] tokenBytes = new byte[TOKEN_BYTES];
        this.secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }
}
