package com.warehouse.voronoi.domain.model;

public record Coordinates(Double lat, Double lon) {
    public static CoordinatesBuilder builder() {
        return new CoordinatesBuilder();
    }

    public static class CoordinatesBuilder {

        private Double lat;
        private Double lon;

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

        public Coordinates build() {
            return new Coordinates(lat, lon);
        }
    }
}
