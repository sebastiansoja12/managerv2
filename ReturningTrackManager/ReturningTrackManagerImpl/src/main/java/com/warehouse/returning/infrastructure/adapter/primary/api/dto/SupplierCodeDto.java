package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = SupplierCodeDto.SupplierCodeDtoBuilder.class)
public final class SupplierCodeDto {
    private final String value;

    SupplierCodeDto(final String value) {
        this.value = value;
    }

    public static SupplierCodeDtoBuilder builder() {
        return new SupplierCodeDtoBuilder();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierCodeDto other)) {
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
        return "SupplierCodeDto(value=" + value + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class SupplierCodeDtoBuilder {

        private String value;

        SupplierCodeDtoBuilder() {
        }

        public SupplierCodeDtoBuilder value(final String value) {
            this.value = value;
            return this;
        }

        public SupplierCodeDto build() {
            return new SupplierCodeDto(value);
        }
    }
}
