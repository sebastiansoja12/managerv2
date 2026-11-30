package com.warehouse.dto;

import java.util.Objects;

public class CoordinatesDto {
    double lat;
    double lon;

    public CoordinatesDto(final double lat, final double lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public static CoordinatesDtoBuilder builder() {
        return new CoordinatesDtoBuilder();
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
        if (!(o instanceof CoordinatesDto other)) {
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
        return "CoordinatesDto(lat=" + lat
                + ", lon=" + lon + ")";
    }

    public static class CoordinatesDtoBuilder {

        private double lat;
        private double lon;

        CoordinatesDtoBuilder() {
        }

        public CoordinatesDtoBuilder lat(final double lat) {
            this.lat = lat;
            return this;
        }

        public CoordinatesDtoBuilder lon(final double lon) {
            this.lon = lon;
            return this;
        }

        public CoordinatesDto build() {
            return new CoordinatesDto(lat, lon);
        }
    }
}
