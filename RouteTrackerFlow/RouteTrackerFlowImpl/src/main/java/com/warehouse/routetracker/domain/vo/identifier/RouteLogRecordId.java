package com.warehouse.routetracker.domain.vo.identifier;

import java.util.UUID;

public record RouteLogRecordId(UUID value) {

    public static RouteLogRecordId nextId() {
        return new RouteLogRecordId(UUID.randomUUID());
    }
}
