package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

public final class DeliveryDto {
    private final Long id;

    public DeliveryDto(final Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryDto other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DeliveryDto(id=" + id + ")";
    }
}
