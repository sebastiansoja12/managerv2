package com.warehouse.deliverymissed.domain.vo;

import java.util.Objects;

public record DeliveryAttemptNumber(Integer value) {

    public DeliveryAttemptNumber next() {
        return new DeliveryAttemptNumber(value + 1);
    }

    public boolean reached(final int attempts) {
        return value >= attempts;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        final DeliveryAttemptNumber that = (DeliveryAttemptNumber) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
