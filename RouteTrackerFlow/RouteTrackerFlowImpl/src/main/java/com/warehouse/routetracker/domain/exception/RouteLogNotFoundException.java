package com.warehouse.routetracker.domain.exception;

import com.warehouse.routetracker.domain.enumeration.RouteLogFailureReason;

public class RouteLogNotFoundException extends RuntimeException {

    public RouteLogNotFoundException() {
        super(RouteLogFailureReason.ROUTE_LOG_NOT_FOUND.message());
    }
}
