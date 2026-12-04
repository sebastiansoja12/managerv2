package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

public final class ParcelIdDto {
    private final Long value;

    public ParcelIdDto(final Long value) {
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
        if (!(o instanceof ParcelIdDto other)) {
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
        return "ParcelIdDto(value=" + value + ")";
    }
}
