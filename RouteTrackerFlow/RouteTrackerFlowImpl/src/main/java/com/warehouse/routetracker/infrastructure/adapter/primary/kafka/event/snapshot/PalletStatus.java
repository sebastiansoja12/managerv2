package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot;

public enum PalletStatus {
    CREATED,
    PREPARING,
    NOT_READY,
    READY,
    LOADED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED,
    EMPTY
}
