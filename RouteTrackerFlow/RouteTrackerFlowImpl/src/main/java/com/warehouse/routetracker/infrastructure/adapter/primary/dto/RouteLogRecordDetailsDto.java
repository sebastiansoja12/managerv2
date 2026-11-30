package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.Objects;
import java.util.Set;

@JsonDeserialize(builder = RouteLogRecordDetailsDto.RouteLogRecordDetailsDtoBuilder.class)
public final class RouteLogRecordDetailsDto {
    private final Set<RouteLogRecordDetailDto> routeLogRecordDetailSet;

    RouteLogRecordDetailsDto(final Set<RouteLogRecordDetailDto> routeLogRecordDetailSet) {
        this.routeLogRecordDetailSet = routeLogRecordDetailSet;
    }

    public static RouteLogRecordDetailsDtoBuilder builder() {
        return new RouteLogRecordDetailsDtoBuilder();
    }

    public Set<RouteLogRecordDetailDto> getRouteLogRecordDetailSet() {
        return routeLogRecordDetailSet;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteLogRecordDetailsDto other)) {
            return false;
        }
        return Objects.equals(routeLogRecordDetailSet, other.routeLogRecordDetailSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeLogRecordDetailSet);
    }

    @Override
    public String toString() {
        return "RouteLogRecordDetailsDto(routeLogRecordDetailSet=" + routeLogRecordDetailSet + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class RouteLogRecordDetailsDtoBuilder {

        private Set<RouteLogRecordDetailDto> routeLogRecordDetailSet;

        RouteLogRecordDetailsDtoBuilder() {
        }

        public RouteLogRecordDetailsDtoBuilder routeLogRecordDetailSet(final Set<RouteLogRecordDetailDto> routeLogRecordDetailSet) {
            this.routeLogRecordDetailSet = routeLogRecordDetailSet;
            return this;
        }

        public RouteLogRecordDetailsDto build() {
            return new RouteLogRecordDetailsDto(routeLogRecordDetailSet);
        }
    }
}
