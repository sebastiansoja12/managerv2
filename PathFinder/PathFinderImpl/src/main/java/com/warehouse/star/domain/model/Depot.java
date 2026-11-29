package com.warehouse.star.domain.model;

import java.util.Objects;

public final class Depot {
    private final String city;

    private final String street;

    private final String country;

    private final String depotCode;

    private final Coordinates coordinates;

    Depot(final String city,
          final String street,
          final String country,
          final String depotCode,
          final Coordinates coordinates) {
        this.city = city;
        this.street = street;
        this.country = country;
        this.depotCode = depotCode;
        this.coordinates = coordinates;
    }

    public boolean getDepotCode(String depotCode) {
        return Objects.equals(this.depotCode, depotCode);
    }

    public static DepotBuilder builder() {
        return new DepotBuilder();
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

    public Coordinates getCoordinates() {
        return coordinates;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Depot other)) {
            return false;
        }
        return Objects.equals(city, other.city)
                && Objects.equals(street, other.street)
                && Objects.equals(country, other.country)
                && Objects.equals(depotCode, other.depotCode)
                && Objects.equals(coordinates, other.coordinates);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, street, country, depotCode, coordinates);
    }

    @Override
    public String toString() {
        return "Depot(city=" + city
                + ", street=" + street
                + ", country=" + country
                + ", depotCode=" + depotCode
                + ", coordinates=" + coordinates + ")";
    }

    public static class DepotBuilder {

        private String city;
        private String street;
        private String country;
        private String depotCode;
        private Coordinates coordinates;

        DepotBuilder() {
        }

        public DepotBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public DepotBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public DepotBuilder country(final String country) {
            this.country = country;
            return this;
        }

        public DepotBuilder depotCode(final String depotCode) {
            this.depotCode = depotCode;
            return this;
        }

        public DepotBuilder coordinates(final Coordinates coordinates) {
            this.coordinates = coordinates;
            return this;
        }

        public Depot build() {
            return new Depot(city, street, country, depotCode, coordinates);
        }
    }
}