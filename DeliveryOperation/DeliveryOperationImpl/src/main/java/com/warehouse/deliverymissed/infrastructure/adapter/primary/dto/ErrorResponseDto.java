package com.warehouse.deliverymissed.infrastructure.adapter.primary.dto;

import java.time.LocalDateTime;
import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ErrorResponseDto.ErrorResponseDtoBuilder.class)
public final class ErrorResponseDto {
    private final LocalDateTime timestamp;
    private final int status;
    private final String error;

    ErrorResponseDto(final LocalDateTime timestamp,
                     final int status,
                     final String error) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
    }

    public static ErrorResponseDtoBuilder builder() {
        return new ErrorResponseDtoBuilder();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ErrorResponseDto other)) {
            return false;
        }
        return Objects.equals(timestamp, other.timestamp)
                && status == other.status
                && Objects.equals(error, other.error);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp, status, error);
    }

    @Override
    public String toString() {
        return "ErrorResponseDto(timestamp=" + timestamp
                + ", status=" + status
                + ", error=" + error + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ErrorResponseDtoBuilder {

        private LocalDateTime timestamp;
        private int status;
        private String error;

        ErrorResponseDtoBuilder() {
        }

        public ErrorResponseDtoBuilder timestamp(final LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ErrorResponseDtoBuilder status(final int status) {
            this.status = status;
            return this;
        }

        public ErrorResponseDtoBuilder error(final String error) {
            this.error = error;
            return this;
        }

        public ErrorResponseDto build() {
            return new ErrorResponseDto(timestamp, status, error);
        }
    }
}
