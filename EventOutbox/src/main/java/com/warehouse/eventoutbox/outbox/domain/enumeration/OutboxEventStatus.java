package com.warehouse.eventoutbox.outbox.domain.enumeration;

public enum OutboxEventStatus {
    PENDING,
    PUBLISHED,
    DEAD,
    CAPTURED
}
