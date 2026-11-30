package com.warehouse.returning.domain.model;

import java.util.Objects;

public class Parcel {

    private Long id;

    private Size parcelSize;

    private String destination;

    private Status status;

    private ParcelType parcelType;

    private Long parcelRelatedId;

    Parcel(final Long id,
           final Size parcelSize,
           final String destination,
           final Status status,
           final ParcelType parcelType,
           final Long parcelRelatedId) {
        this.id = id;
        this.parcelSize = parcelSize;
        this.destination = destination;
        this.status = status;
        this.parcelType = parcelType;
        this.parcelRelatedId = parcelRelatedId;
    }

    public static ParcelBuilder builder() {
        return new ParcelBuilder();
    }

    public Long getId() {
        return id;
    }

    public Size getParcelSize() {
        return parcelSize;
    }

    public String getDestination() {
        return destination;
    }

    public Status getStatus() {
        return status;
    }

    public ParcelType getParcelType() {
        return parcelType;
    }

    public Long getParcelRelatedId() {
        return parcelRelatedId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setParcelSize(final Size parcelSize) {
        this.parcelSize = parcelSize;
    }

    public void setDestination(final String destination) {
        this.destination = destination;
    }

    public void setStatus(final Status status) {
        this.status = status;
    }

    public void setParcelType(final ParcelType parcelType) {
        this.parcelType = parcelType;
    }

    public void setParcelRelatedId(final Long parcelRelatedId) {
        this.parcelRelatedId = parcelRelatedId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Parcel other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(parcelSize, other.parcelSize)
                && Objects.equals(destination, other.destination)
                && Objects.equals(status, other.status)
                && Objects.equals(parcelType, other.parcelType)
                && Objects.equals(parcelRelatedId, other.parcelRelatedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, parcelSize, destination, status, parcelType, parcelRelatedId);
    }

    @Override
    public String toString() {
        return "Parcel(id=" + id
                + ", parcelSize=" + parcelSize
                + ", destination=" + destination
                + ", status=" + status
                + ", parcelType=" + parcelType
                + ", parcelRelatedId=" + parcelRelatedId + ")";
    }

    public static class ParcelBuilder {

        private Long id;
        private Size parcelSize;
        private String destination;
        private Status status;
        private ParcelType parcelType;
        private Long parcelRelatedId;

        ParcelBuilder() {
        }

        public ParcelBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public ParcelBuilder parcelSize(final Size parcelSize) {
            this.parcelSize = parcelSize;
            return this;
        }

        public ParcelBuilder destination(final String destination) {
            this.destination = destination;
            return this;
        }

        public ParcelBuilder status(final Status status) {
            this.status = status;
            return this;
        }

        public ParcelBuilder parcelType(final ParcelType parcelType) {
            this.parcelType = parcelType;
            return this;
        }

        public ParcelBuilder parcelRelatedId(final Long parcelRelatedId) {
            this.parcelRelatedId = parcelRelatedId;
            return this;
        }

        public Parcel build() {
            return new Parcel(id, parcelSize, destination, status, parcelType, parcelRelatedId);
        }
    }
}
