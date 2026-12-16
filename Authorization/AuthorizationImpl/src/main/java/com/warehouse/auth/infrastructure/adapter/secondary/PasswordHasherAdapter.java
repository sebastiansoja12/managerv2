package com.warehouse.auth.infrastructure.adapter.secondary;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.warehouse.auth.application.port.secondary.PasswordHasher;

public class PasswordHasherAdapter implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    public PasswordHasherAdapter(final PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String hash(final String rawPassword) {
        return this.passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(final String rawPassword, final String hashedPassword) {
        return this.passwordEncoder.matches(rawPassword, hashedPassword);
    }
}
