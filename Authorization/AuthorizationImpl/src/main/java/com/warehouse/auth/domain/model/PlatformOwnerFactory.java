package com.warehouse.auth.domain.model;

import java.time.Clock;
import java.time.Instant;

import com.warehouse.commonassets.identificator.PlatformOwnerId;

public class PlatformOwnerFactory {

    private final Clock clock;

    public PlatformOwnerFactory(final Clock clock) {
        this.clock = clock;
    }

    public PlatformOwner create(final PlatformOwnerId platformOwnerId,
                                final String username,
                                final String encodedPassword,
                                final String firstName,
                                final String lastName,
                                final String email) {
        return PlatformOwner.issue(platformOwnerId, username, encodedPassword, firstName, lastName, email,
                Instant.now(clock));
    }
}
