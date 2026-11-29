package com.warehouse.eventoutbox.outbox.domain.enumeration;

public enum OutboxPublisher {
    /** The relay polls and sends PENDING rows. */
    RELAY,
    /** Debezium captures CAPTURED rows from the database log. */
    DEBEZIUM
}
