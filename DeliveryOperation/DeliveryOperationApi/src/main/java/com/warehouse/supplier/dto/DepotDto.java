package com.warehouse.supplier.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = DepotDto.DepotDtoBuilder.class)
public final class DepotDto {

    private final String city;

    private final String street;

    private final String country;

    private final String depotCode;

    DepotDto(final String city,
             final String street,
             final String country,
             final String depotCode) {
        this.city = city;
        this.street = street;
        this.country = country;
        this.depotCode = depotCode;
    }

    public static DepotDtoBuilder builder() {
        return new DepotDtoBuilder();
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getCountry() {
        return country;
    }

    public String getDepotCode() {
        return depotCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DepotDto other)) {
            return false;
        }
        return Objects.equals(city, other.city)
                && Objects.equals(street, other.street)
                && Objects.equals(country, other.country)
                && Objects.equals(depotCode, other.depotCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, street, country, depotCode);
    }

    @Override
    public String toString() {
        return "DepotDto(city=" + city
                + ", street=" + street
                + ", country=" + country
                + ", depotCode=" + depotCode + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class DepotDtoBuilder {

        private String city;
        private String street;
        private String country;
        private String depotCode;

        DepotDtoBuilder() {
        }

        public DepotDtoBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public DepotDtoBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public DepotDtoBuilder country(final String country) {
            this.country = country;
            return this;
        }

        public DepotDtoBuilder depotCode(final String depotCode) {
            this.depotCode = depotCode;
            return this;
        }

        public DepotDto build() {
            return new DepotDto(city, street, country, depotCode);
        }
    }
}
