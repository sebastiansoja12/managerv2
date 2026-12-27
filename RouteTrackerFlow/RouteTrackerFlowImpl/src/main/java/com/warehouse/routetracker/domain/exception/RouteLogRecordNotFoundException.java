package com.warehouse.routetracker.domain.exception;

import com.warehouse.routetracker.domain.enumeration.RouteLogFailureReason;

public class RouteLogRecordNotFoundException extends RuntimeException {

    public RouteLogRecordNotFoundException() {
        super(RouteLogFailureReason.ROUTE_LOG_NOT_FOUND.message());
    }
}
