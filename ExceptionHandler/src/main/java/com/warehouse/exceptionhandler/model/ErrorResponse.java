package com.warehouse.exceptionhandler.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;

    public ErrorResponse() {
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

    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(final int status) {
        this.status = status;
    }

    public void setError(final String error) {
        this.error = error;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ErrorResponse other)) {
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
        return "ErrorResponse(timestamp=" + timestamp
                + ", status=" + status
                + ", error=" + error + ")";
    }
}
