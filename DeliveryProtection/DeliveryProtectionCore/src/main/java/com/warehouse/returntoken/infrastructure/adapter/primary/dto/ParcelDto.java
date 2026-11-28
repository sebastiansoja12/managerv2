package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ParcelDto.ParcelDtoBuilder.class)
public final class ParcelDto {
    private final Long id;
    private final Long parcelRelatedId;
    private final ParcelStatusDto parcelStatus;
    private final Boolean locked;

    ParcelDto(final Long id,
              final Long parcelRelatedId,
              final ParcelStatusDto parcelStatus,
              final Boolean locked) {
        this.id = id;
        this.parcelRelatedId = parcelRelatedId;
        this.parcelStatus = parcelStatus;
        this.locked = locked;
    }

    public static ParcelDtoBuilder builder() {
        return new ParcelDtoBuilder();
    }

    public Long getId() {
        return id;
    }

    public Long getParcelRelatedId() {
        return parcelRelatedId;
    }

    public ParcelStatusDto getParcelStatus() {
        return parcelStatus;
    }

    public Boolean getLocked() {
        return locked;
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
                && Objects.equals(parcelRelatedId, other.parcelRelatedId)
                && Objects.equals(parcelStatus, other.parcelStatus)
                && Objects.equals(locked, other.locked);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, parcelRelatedId, parcelStatus, locked);
    }

    @Override
    public String toString() {
        return "ParcelDto(id=" + id
                + ", parcelRelatedId=" + parcelRelatedId
                + ", parcelStatus=" + parcelStatus
                + ", locked=" + locked + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ParcelDtoBuilder {

        private Long id;
        private Long parcelRelatedId;
        private ParcelStatusDto parcelStatus;
        private Boolean locked;

        ParcelDtoBuilder() {
        }

        public ParcelDtoBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public ParcelDtoBuilder parcelRelatedId(final Long parcelRelatedId) {
            this.parcelRelatedId = parcelRelatedId;
            return this;
        }

        public ParcelDtoBuilder parcelStatus(final ParcelStatusDto parcelStatus) {
            this.parcelStatus = parcelStatus;
            return this;
        }

        public ParcelDtoBuilder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public ParcelDto build() {
            return new ParcelDto(id, parcelRelatedId, parcelStatus, locked);
        }
    }
}
