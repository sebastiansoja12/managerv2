package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

import com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.enumeration.ParcelTypeDto;

public class ParcelDto {

    ParcelIdDto parcelId;

    ParcelTypeDto parcelType;

    Long parcelRelatedId;

    String destination;

    public ParcelDto() {
    }

    public ParcelDto(final ParcelIdDto parcelId,
                     final ParcelTypeDto parcelType,
                     final Long parcelRelatedId,
                     final String destination) {
        this.parcelId = parcelId;
        this.parcelType = parcelType;
        this.parcelRelatedId = parcelRelatedId;
        this.destination = destination;
    }

    public static ParcelDtoBuilder builder() {
        return new ParcelDtoBuilder();
    }

    public ParcelIdDto getParcelId() {
        return parcelId;
    }

    public ParcelTypeDto getParcelType() {
        return parcelType;
    }

    public Long getParcelRelatedId() {
        return parcelRelatedId;
    }

    public String getDestination() {
        return destination;
    }

    public void setParcelId(final ParcelIdDto parcelId) {
        this.parcelId = parcelId;
    }

    public void setParcelType(final ParcelTypeDto parcelType) {
        this.parcelType = parcelType;
    }

    public void setParcelRelatedId(final Long parcelRelatedId) {
        this.parcelRelatedId = parcelRelatedId;
    }

    public void setDestination(final String destination) {
        this.destination = destination;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParcelDto other)) {
            return false;
        }
        return Objects.equals(parcelId, other.parcelId)
                && Objects.equals(parcelType, other.parcelType)
                && Objects.equals(parcelRelatedId, other.parcelRelatedId)
                && Objects.equals(destination, other.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, parcelType, parcelRelatedId, destination);
    }

    @Override
    public String toString() {
        return "ParcelDto(parcelId=" + parcelId
                + ", parcelType=" + parcelType
                + ", parcelRelatedId=" + parcelRelatedId
                + ", destination=" + destination + ")";
    }

    public static class ParcelDtoBuilder {

        private ParcelIdDto parcelId;
        private ParcelTypeDto parcelType;
        private Long parcelRelatedId;
        private String destination;

        ParcelDtoBuilder() {
        }

        public ParcelDtoBuilder parcelId(final ParcelIdDto parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public ParcelDtoBuilder parcelType(final ParcelTypeDto parcelType) {
            this.parcelType = parcelType;
            return this;
        }

        public ParcelDtoBuilder parcelRelatedId(final Long parcelRelatedId) {
            this.parcelRelatedId = parcelRelatedId;
            return this;
        }

        public ParcelDtoBuilder destination(final String destination) {
            this.destination = destination;
            return this;
        }

        public ParcelDto build() {
            return new ParcelDto(parcelId, parcelType, parcelRelatedId, destination);
        }
    }
}