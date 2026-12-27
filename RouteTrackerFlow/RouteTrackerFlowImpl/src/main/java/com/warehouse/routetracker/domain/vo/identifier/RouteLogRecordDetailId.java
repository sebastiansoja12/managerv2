package com.warehouse.routetracker.domain.vo.identifier;

import java.util.UUID;

public record RouteLogRecordDetailId(Long value) {

    public static RouteLogRecordDetailId nextId() {
        return new RouteLogRecordDetailId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
    }
}
