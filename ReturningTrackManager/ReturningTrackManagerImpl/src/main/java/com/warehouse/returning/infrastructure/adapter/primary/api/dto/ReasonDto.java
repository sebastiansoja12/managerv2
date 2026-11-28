package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ReasonDto.ReasonDtoBuilder.class)
public final class ReasonDto {
    private final String value;

    ReasonDto(final String value) {
        this.value = value;
    }

    public static ReasonDtoBuilder builder() {
        return new ReasonDtoBuilder();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReasonDto other)) {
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
        return "ReasonDto(value=" + value + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ReasonDtoBuilder {

        private String value;

        ReasonDtoBuilder() {
        }

        public ReasonDtoBuilder value(final String value) {
            this.value = value;
            return this;
        }

        public ReasonDto build() {
            return new ReasonDto(value);
        }
    }
}
