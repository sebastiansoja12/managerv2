package com.warehouse.eventoutbox.outbox.application.service;

import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxPublisher;
import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.eventoutbox.system.SystemVariables;

/**
 * Decides, at the moment a row is written, which mechanism publishes it, from the system variable
 * {@code outbox.publisher}. The relay always runs and drains PENDING rows, so switching in either direction loses
 * and duplicates nothing, but until the rows written before the switch are sent, events of one key may be published
 * out of order.
 */
public class OutboxPublicationMode {

    private final SystemVariables systemVariables;
    private final SystemVariableDefinition<OutboxPublisher> publisher;

    public OutboxPublicationMode(final SystemVariables systemVariables,
                                 final SystemVariableDefinition<OutboxPublisher> publisher) {
        this.systemVariables = systemVariables;
        this.publisher = publisher;
    }

    public OutboxPublisher current() {
        return this.systemVariables.get(this.publisher);
    }

    public boolean changeDataCapture() {
        return current() == OutboxPublisher.DEBEZIUM;
    }
}
