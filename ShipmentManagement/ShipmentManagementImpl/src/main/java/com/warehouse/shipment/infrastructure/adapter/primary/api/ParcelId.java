package com.warehouse.shipment.infrastructure.adapter.primary.api;

import java.util.Objects;

public final class ParcelId {
    private final Long value;

    public ParcelId(final Long value) {
        this.value = value;
    }

    public Long getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParcelId other)) {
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
        return "ParcelId(value=" + value + ")";
    }
}
