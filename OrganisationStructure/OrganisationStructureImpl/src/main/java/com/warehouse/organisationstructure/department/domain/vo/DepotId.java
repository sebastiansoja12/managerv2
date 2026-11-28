package com.warehouse.organisationstructure.department.domain.vo;

import java.util.Objects;

public final class DepotId {
    private final Long value;

    public DepotId(final Long value) {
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
        if (!(o instanceof DepotId other)) {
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
        return "DepotId(value=" + value + ")";
    }
}
