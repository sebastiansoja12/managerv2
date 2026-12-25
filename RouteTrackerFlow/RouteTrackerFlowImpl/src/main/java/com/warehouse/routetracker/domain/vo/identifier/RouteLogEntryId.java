package com.warehouse.routetracker.domain.vo.identifier;

import java.util.UUID;

public record RouteLogEntryId(Long value) {

    public static RouteLogEntryId nextId() {
        return new RouteLogEntryId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
    }
}
