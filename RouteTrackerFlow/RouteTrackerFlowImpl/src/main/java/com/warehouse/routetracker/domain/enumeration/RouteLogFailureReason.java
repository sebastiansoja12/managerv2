package com.warehouse.routetracker.domain.enumeration;

public enum RouteLogFailureReason {

    ROUTE_LOG_NOT_FOUND("Route log was not found"),
    CHANGE_NOT_ALLOWED("Change does not match the route log target");

    private final String message;

    RouteLogFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
