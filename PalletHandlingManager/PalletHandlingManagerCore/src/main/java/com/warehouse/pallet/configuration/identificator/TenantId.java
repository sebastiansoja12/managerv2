package com.warehouse.pallet.configuration.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record TenantId(Long value) {

    public TenantId {
        if (value == null) {
            throw new IllegalArgumentException("Tenant id cannot be null");
        }
    }
}
