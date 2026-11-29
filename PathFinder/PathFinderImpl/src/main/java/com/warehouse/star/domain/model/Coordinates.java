package com.warehouse.star.domain.model;

import java.util.Objects;

public class Coordinates {

    double lat;
    double lon;

    public Coordinates() {
    }

    public Coordinates(final double lat, final double lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public static CoordinatesBuilder builder() {
        return new CoordinatesBuilder();
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLat(final double lat) {
        this.lat = lat;
    }

    public void setLon(final double lon) {
        this.lon = lon;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coordinates other)) {
            return false;
        }
        return Double.compare(lat, other.lat) == 0
                && Double.compare(lon, other.lon) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(lat, lon);
    }

    @Override
    public String toString() {
        return "Coordinates(lat=" + lat
                + ", lon=" + lon + ")";
    }

    public static class CoordinatesBuilder {

        private double lat;
        private double lon;

        CoordinatesBuilder() {
        }

        public CoordinatesBuilder lat(final double lat) {
            this.lat = lat;
            return this;
        }

        public CoordinatesBuilder lon(final double lon) {
            this.lon = lon;
            return this;
        }

        public Coordinates build() {
            return new Coordinates(lat, lon);
        }
    }
}
