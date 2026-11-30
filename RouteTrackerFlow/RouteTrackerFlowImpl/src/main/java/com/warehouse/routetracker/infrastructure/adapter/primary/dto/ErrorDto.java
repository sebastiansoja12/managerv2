package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ErrorDto.ErrorDtoBuilder.class)
public final class ErrorDto {
    private final String value;

    ErrorDto(final String value) {
        this.value = value;
    }

    public static ErrorDtoBuilder builder() {
        return new ErrorDtoBuilder();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ErrorDto other)) {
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
        return "ErrorDto(value=" + value + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ErrorDtoBuilder {

        private String value;

        ErrorDtoBuilder() {
        }

        public ErrorDtoBuilder value(final String value) {
            this.value = value;
            return this;
        }

        public ErrorDto build() {
            return new ErrorDto(value);
        }
    }
}
