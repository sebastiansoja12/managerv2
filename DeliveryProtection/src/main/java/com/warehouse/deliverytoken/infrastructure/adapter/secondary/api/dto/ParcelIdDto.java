package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

public class ParcelIdDto {
    Long value;

    public ParcelIdDto() {
    }

    public ParcelIdDto(final Long value) {
        this.value = value;
    }

    public static ParcelIdDtoBuilder builder() {
        return new ParcelIdDtoBuilder();
    }

    public Long getValue() {
        return value;
    }

    public void setValue(final Long value) {
        this.value = value;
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

    public static class ParcelIdDtoBuilder {

        private Long value;

        ParcelIdDtoBuilder() {
        }

        public ParcelIdDtoBuilder value(final Long value) {
            this.value = value;
            return this;
        }

        public ParcelIdDto build() {
            return new ParcelIdDto(value);
        }
    }
}
