package com.warehouse.auth.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.PlatformOwnerId;

public record PlatformOwnerState(PlatformOwnerId platformOwnerId,
                                 String username,
                                 String password,
                                 String firstName,
                                 String lastName,
                                 String email,
                                 Boolean deleted,
                                 Instant createdAt,
                                 Instant updatedAt) {
}
