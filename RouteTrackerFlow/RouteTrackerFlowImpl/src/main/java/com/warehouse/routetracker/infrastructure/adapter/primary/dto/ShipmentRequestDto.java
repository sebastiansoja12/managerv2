package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ShipmentRequestDto.ShipmentRequestDtoBuilder.class)
public final class ShipmentRequestDto {

    private final Long shipmentId;

    ShipmentRequestDto(final Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public static ShipmentRequestDtoBuilder builder() {
        return new ShipmentRequestDtoBuilder();
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShipmentRequestDto other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId);
    }

    @Override
    public String toString() {
        return "ShipmentRequestDto(shipmentId=" + shipmentId + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ShipmentRequestDtoBuilder {

        private Long shipmentId;

        ShipmentRequestDtoBuilder() {
        }

        public ShipmentRequestDtoBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ShipmentRequestDto build() {
            return new ShipmentRequestDto(shipmentId);
        }
    }
}
