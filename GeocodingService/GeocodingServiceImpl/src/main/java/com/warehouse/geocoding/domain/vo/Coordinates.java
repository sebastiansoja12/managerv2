package com.warehouse.geocoding.domain.vo;

public record Coordinates(Double lat, Double lon, boolean approximate) {

    public Coordinates(final Double lat, final Double lon) {
        this(lat, lon, false);
    }

    public static CoordinatesBuilder builder() {
        return new CoordinatesBuilder();
    }

    public static class CoordinatesBuilder {

        private Double lat;
        private Double lon;
        private boolean approximate;

        CoordinatesBuilder() {
        }

        public CoordinatesBuilder lat(final Double lat) {
            this.lat = lat;
            return this;
        }

        public CoordinatesBuilder lon(final Double lon) {
            this.lon = lon;
            return this;
        }

        public CoordinatesBuilder approximate(final boolean approximate) {
            this.approximate = approximate;
            return this;
        }

        public Coordinates build() {
            return new Coordinates(lat, lon, approximate);
        }
    }
}
