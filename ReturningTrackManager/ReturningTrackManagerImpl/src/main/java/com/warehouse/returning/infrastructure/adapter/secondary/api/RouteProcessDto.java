package com.warehouse.returning.infrastructure.adapter.secondary.api;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.Objects;
import java.util.UUID;

@JsonDeserialize(builder = RouteProcessDto.RouteProcessDtoBuilder.class)
public final class RouteProcessDto {
    private final Long parcelId;
    private final UUID processId;

    RouteProcessDto(final Long parcelId, final UUID processId) {
        this.parcelId = parcelId;
        this.processId = processId;
    }

    public static RouteProcessDtoBuilder builder() {
        return new RouteProcessDtoBuilder();
    }

    public Long getParcelId() {
        return parcelId;
    }

    public UUID getProcessId() {
        return processId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteProcessDto other)) {
            return false;
        }
        return Objects.equals(parcelId, other.parcelId)
                && Objects.equals(processId, other.processId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, processId);
    }

    @Override
    public String toString() {
        return "RouteProcessDto(parcelId=" + parcelId
                + ", processId=" + processId + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class RouteProcessDtoBuilder {

        private Long parcelId;
        private UUID processId;

        RouteProcessDtoBuilder() {
        }

        public RouteProcessDtoBuilder parcelId(final Long parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public RouteProcessDtoBuilder processId(final UUID processId) {
            this.processId = processId;
            return this;
        }

        public RouteProcessDto build() {
            return new RouteProcessDto(parcelId, processId);
        }
    }
}
