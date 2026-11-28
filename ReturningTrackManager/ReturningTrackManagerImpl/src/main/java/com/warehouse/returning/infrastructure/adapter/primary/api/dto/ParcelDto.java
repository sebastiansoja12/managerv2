package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ParcelDto.ParcelDtoBuilder.class)
public final class ParcelDto {
    private final Long id;

    private final SizeDto parcelSize;

    private final String destination;

    private final StatusDto status;

    private final ParcelTypeDto parcelType;

    private final Long parcelRelatedId;

    ParcelDto(final Long id,
              final SizeDto parcelSize,
              final String destination,
              final StatusDto status,
              final ParcelTypeDto parcelType,
              final Long parcelRelatedId) {
        this.id = id;
        this.parcelSize = parcelSize;
        this.destination = destination;
        this.status = status;
        this.parcelType = parcelType;
        this.parcelRelatedId = parcelRelatedId;
    }

    public static ParcelDtoBuilder builder() {
        return new ParcelDtoBuilder();
    }

    public Long getId() {
        return id;
    }

    public SizeDto getParcelSize() {
        return parcelSize;
    }

    public String getDestination() {
        return destination;
    }

    public StatusDto getStatus() {
        return status;
    }

    public ParcelTypeDto getParcelType() {
        return parcelType;
    }

    public Long getParcelRelatedId() {
        return parcelRelatedId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParcelDto other)) {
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
        return "ParcelDto(id=" + id
                + ", parcelSize=" + parcelSize
                + ", destination=" + destination
                + ", status=" + status
                + ", parcelType=" + parcelType
                + ", parcelRelatedId=" + parcelRelatedId + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ParcelDtoBuilder {

        private Long id;
        private SizeDto parcelSize;
        private String destination;
        private StatusDto status;
        private ParcelTypeDto parcelType;
        private Long parcelRelatedId;

        ParcelDtoBuilder() {
        }

        public ParcelDtoBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public ParcelDtoBuilder parcelSize(final SizeDto parcelSize) {
            this.parcelSize = parcelSize;
            return this;
        }

        public ParcelDtoBuilder destination(final String destination) {
            this.destination = destination;
            return this;
        }

        public ParcelDtoBuilder status(final StatusDto status) {
            this.status = status;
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

        public ParcelDto build() {
            return new ParcelDto(id, parcelSize, destination, status, parcelType, parcelRelatedId);
        }
    }
}
