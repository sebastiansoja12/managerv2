package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = RouteResponseDto.RouteResponseDtoBuilder.class)
public final class RouteResponseDto {
    private final UUID id;
    private final Long shipmentId;

    RouteResponseDto(final UUID id, final Long shipmentId) {
        this.id = id;
        this.shipmentId = shipmentId;
    }

    public static RouteResponseDtoBuilder builder() {
        return new RouteResponseDtoBuilder();
    }

    public UUID getId() {
        return id;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteResponseDto other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(shipmentId, other.shipmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, shipmentId);
    }

    @Override
    public String toString() {
        return "RouteResponseDto(id=" + id
                + ", shipmentId=" + shipmentId + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class RouteResponseDtoBuilder {

        private UUID id;
        private Long shipmentId;

        RouteResponseDtoBuilder() {
        }

        public RouteResponseDtoBuilder id(final UUID id) {
            this.id = id;
            return this;
        }

        public RouteResponseDtoBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public RouteResponseDto build() {
            return new RouteResponseDto(id, shipmentId);
        }
    }
}
