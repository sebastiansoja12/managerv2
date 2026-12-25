package com.warehouse.routetracker.domain.enumeration;

public enum RouteLogFailureReason {

    ROUTE_LOG_NOT_FOUND("Route log was not found");

    private final String message;

    RouteLogFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
