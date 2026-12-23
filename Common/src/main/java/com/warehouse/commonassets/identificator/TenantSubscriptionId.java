package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record TenantSubscriptionId(UUID value) implements ObjectValue<UUID>, Serializable {

    public static TenantSubscriptionId generate() {
        return new TenantSubscriptionId(UUID.randomUUID());
    }
}
