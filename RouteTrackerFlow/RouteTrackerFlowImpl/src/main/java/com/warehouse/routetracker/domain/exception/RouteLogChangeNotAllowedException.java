package com.warehouse.routetracker.domain.exception;

import com.warehouse.routetracker.domain.enumeration.RouteLogFailureReason;

public class RouteLogChangeNotAllowedException extends RuntimeException {

    public RouteLogChangeNotAllowedException(final RouteLogFailureReason reason) {
        super(reason.message());
    }
}
