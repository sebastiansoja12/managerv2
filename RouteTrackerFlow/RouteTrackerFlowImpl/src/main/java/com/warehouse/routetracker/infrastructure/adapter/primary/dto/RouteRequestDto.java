package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = RouteRequestDto.RouteRequestDtoBuilder.class)
public final class RouteRequestDto {
    private final Long shipmentId;
    private final String username;
    private final String supplierCode;
    private final String depotCode;

    RouteRequestDto(final Long shipmentId,
                    final String username,
                    final String supplierCode,
                    final String depotCode) {
        this.shipmentId = shipmentId;
        this.username = username;
        this.supplierCode = supplierCode;
        this.depotCode = depotCode;
    }

    public static RouteRequestDtoBuilder builder() {
        return new RouteRequestDtoBuilder();
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getUsername() {
        return username;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDepotCode() {
        return depotCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteRequestDto other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(username, other.username)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(depotCode, other.depotCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId, username, supplierCode, depotCode);
    }

    @Override
    public String toString() {
        return "RouteRequestDto(shipmentId=" + shipmentId
                + ", username=" + username
                + ", supplierCode=" + supplierCode
                + ", depotCode=" + depotCode + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class RouteRequestDtoBuilder {

        private Long shipmentId;
        private String username;
        private String supplierCode;
        private String depotCode;

        RouteRequestDtoBuilder() {
        }

        public RouteRequestDtoBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public RouteRequestDtoBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public RouteRequestDtoBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public RouteRequestDtoBuilder depotCode(final String depotCode) {
            this.depotCode = depotCode;
            return this;
        }

        public RouteRequestDto build() {
            return new RouteRequestDto(shipmentId, username, supplierCode, depotCode);
        }
    }
}
