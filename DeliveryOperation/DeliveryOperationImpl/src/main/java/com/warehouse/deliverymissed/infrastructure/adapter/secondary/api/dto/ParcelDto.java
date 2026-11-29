package com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ParcelDto.ParcelDtoBuilder.class)
public final class ParcelDto {

    private final ShipmentIdDto parcelId;

    private final ShipmentStatusDto parcelStatus;

    ParcelDto(final ShipmentIdDto parcelId, final ShipmentStatusDto parcelStatus) {
        this.parcelId = parcelId;
        this.parcelStatus = parcelStatus;
    }

    public static ParcelDtoBuilder builder() {
        return new ParcelDtoBuilder();
    }

    public ShipmentIdDto getParcelId() {
        return parcelId;
    }

    public ShipmentStatusDto getParcelStatus() {
        return parcelStatus;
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
                && Objects.equals(parcelStatus, other.parcelStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, parcelStatus);
    }

    @Override
    public String toString() {
        return "ParcelDto(parcelId=" + parcelId
                + ", parcelStatus=" + parcelStatus + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ParcelDtoBuilder {

        private ShipmentIdDto parcelId;
        private ShipmentStatusDto parcelStatus;

        ParcelDtoBuilder() {
        }

        public ParcelDtoBuilder parcelId(final ShipmentIdDto parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public ParcelDtoBuilder parcelStatus(final ShipmentStatusDto parcelStatus) {
            this.parcelStatus = parcelStatus;
            return this;
        }

        public ParcelDto build() {
            return new ParcelDto(parcelId, parcelStatus);
        }
    }
}
