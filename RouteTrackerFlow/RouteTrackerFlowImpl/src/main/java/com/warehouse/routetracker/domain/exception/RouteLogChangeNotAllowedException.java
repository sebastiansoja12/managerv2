package com.warehouse.routetracker.domain.exception;

import com.warehouse.routetracker.domain.enumeration.RouteLogFailureReason;

public class RouteLogChangeNotAllowedException extends RuntimeException {

    public RouteLogChangeNotAllowedException() {
        super(RouteLogFailureReason.CHANGE_NOT_ALLOWED.message());
    }
}
