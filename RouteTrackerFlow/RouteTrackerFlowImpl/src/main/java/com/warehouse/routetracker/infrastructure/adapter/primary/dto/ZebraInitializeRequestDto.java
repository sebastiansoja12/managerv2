package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = ZebraInitializeRequestDto.ZebraInitializeRequestDtoBuilder.class)
public final class ZebraInitializeRequestDto {
    private final Long shipmentId;
    private final ProcessTypeDto processType;

    ZebraInitializeRequestDto(final Long shipmentId, final ProcessTypeDto processType) {
        this.shipmentId = shipmentId;
        this.processType = processType;
    }

    public static ZebraInitializeRequestDtoBuilder builder() {
        return new ZebraInitializeRequestDtoBuilder();
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public ProcessTypeDto getProcessType() {
        return processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ZebraInitializeRequestDto other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(processType, other.processType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId, processType);
    }

    @Override
    public String toString() {
        return "ZebraInitializeRequestDto(shipmentId=" + shipmentId
                + ", processType=" + processType + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ZebraInitializeRequestDtoBuilder {

        private Long shipmentId;
        private ProcessTypeDto processType;

        ZebraInitializeRequestDtoBuilder() {
        }

        public ZebraInitializeRequestDtoBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ZebraInitializeRequestDtoBuilder processType(final ProcessTypeDto processType) {
            this.processType = processType;
            return this;
        }

        public ZebraInitializeRequestDto build() {
            return new ZebraInitializeRequestDto(shipmentId, processType);
        }
    }
}
