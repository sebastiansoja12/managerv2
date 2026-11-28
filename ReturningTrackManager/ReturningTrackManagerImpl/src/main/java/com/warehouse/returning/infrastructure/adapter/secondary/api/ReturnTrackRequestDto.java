package com.warehouse.returning.infrastructure.adapter.secondary.api;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ReturnTrackRequestDto.ReturnTrackRequestDtoBuilder.class)
public final class ReturnTrackRequestDto {
    private final Long parcelId;
    private final ProcessTypeDto processType;
    private final String username;
    private final String depotCode;

    ReturnTrackRequestDto(final Long parcelId,
                          final ProcessTypeDto processType,
                          final String username,
                          final String depotCode) {
        this.parcelId = parcelId;
        this.processType = processType;
        this.username = username;
        this.depotCode = depotCode;
    }

    public static ReturnTrackRequestDtoBuilder builder() {
        return new ReturnTrackRequestDtoBuilder();
    }

    public Long getParcelId() {
        return parcelId;
    }

    public ProcessTypeDto getProcessType() {
        return processType;
    }

    public String getUsername() {
        return username;
    }

    public String getDepotCode() {
        return depotCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReturnTrackRequestDto other)) {
            return false;
        }
        return Objects.equals(parcelId, other.parcelId)
                && Objects.equals(processType, other.processType)
                && Objects.equals(username, other.username)
                && Objects.equals(depotCode, other.depotCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, processType, username, depotCode);
    }

    @Override
    public String toString() {
        return "ReturnTrackRequestDto(parcelId=" + parcelId
                + ", processType=" + processType
                + ", username=" + username
                + ", depotCode=" + depotCode + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ReturnTrackRequestDtoBuilder {

        private Long parcelId;
        private ProcessTypeDto processType;
        private String username;
        private String depotCode;

        ReturnTrackRequestDtoBuilder() {
        }

        public ReturnTrackRequestDtoBuilder parcelId(final Long parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public ReturnTrackRequestDtoBuilder processType(final ProcessTypeDto processType) {
            this.processType = processType;
            return this;
        }

        public ReturnTrackRequestDtoBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public ReturnTrackRequestDtoBuilder depotCode(final String depotCode) {
            this.depotCode = depotCode;
            return this;
        }

        public ReturnTrackRequestDto build() {
            return new ReturnTrackRequestDto(parcelId, processType, username, depotCode);
        }
    }
}
