package com.warehouse.deliverytoken.infrastructure.adapter.secondary.model;

import java.util.Objects;

public final class SupplierToken {
    private final String value;

    public SupplierToken(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierToken other)) {
            return false;
        }
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "SupplierToken(value=" + value + ")";
    }
}
