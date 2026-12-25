package com.warehouse.routetracker.domain.vo.identifier;

import java.util.UUID;

public record RouteLogId(UUID value) {

    public static RouteLogId nextId() {
        return new RouteLogId(UUID.randomUUID());
    }
}
