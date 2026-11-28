package com.warehouse.returning.infrastructure.adapter.primary.api;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = DeleteReturnResponse.DeleteReturnResponseBuilder.class)
public final class DeleteReturnResponse {
    private final ResponseStatus responseStatus;

    public DeleteReturnResponse(final ResponseStatus responseStatus) {
        this.responseStatus = responseStatus;
    }

    public static DeleteReturnResponseBuilder builder() {
        return new DeleteReturnResponseBuilder();
    }

    public ResponseStatus getResponseStatus() {
        return responseStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeleteReturnResponse other)) {
            return false;
        }
        return Objects.equals(responseStatus, other.responseStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(responseStatus);
    }

    @Override
    public String toString() {
        return "DeleteReturnResponse(responseStatus=" + responseStatus + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class DeleteReturnResponseBuilder {

        private ResponseStatus responseStatus;

        DeleteReturnResponseBuilder() {
        }

        public DeleteReturnResponseBuilder responseStatus(final ResponseStatus responseStatus) {
            this.responseStatus = responseStatus;
            return this;
        }

        public DeleteReturnResponse build() {
            return new DeleteReturnResponse(responseStatus);
        }
    }
}
