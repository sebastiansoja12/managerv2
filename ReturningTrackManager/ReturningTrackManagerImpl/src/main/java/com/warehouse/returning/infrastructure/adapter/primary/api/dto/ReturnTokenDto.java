package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ReturnTokenDto.ReturnTokenDtoBuilder.class)
public final class ReturnTokenDto {
    private final String value;

    ReturnTokenDto(final String value) {
        this.value = value;
    }

    public static ReturnTokenDtoBuilder builder() {
        return new ReturnTokenDtoBuilder();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReturnTokenDto other)) {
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
        return "ReturnTokenDto(value=" + value + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ReturnTokenDtoBuilder {

        private String value;

        ReturnTokenDtoBuilder() {
        }

        public ReturnTokenDtoBuilder value(final String value) {
            this.value = value;
            return this;
        }

        public ReturnTokenDto build() {
            return new ReturnTokenDto(value);
        }
    }
}
