package com.warehouse.eventoutbox.outbox.configuration;

import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxPublisher;
import com.warehouse.eventoutbox.system.SystemVariableDefinition;

public final class OutboxSystemVariables {

    public static final String PUBLISHER_KEY = "outbox.publisher";

    private OutboxSystemVariables() {
    }

    /** Which mechanism publishes new outbox rows; the default comes from manager.events.outbox.debezium.enabled. */
    public static SystemVariableDefinition<OutboxPublisher> publisher(final OutboxPublisher defaultPublisher) {
        return SystemVariableDefinition.ofEnum(PUBLISHER_KEY, OutboxPublisher.class, defaultPublisher,
                "Publikacja zdarzeń z outboxa do Kafki we wszystkich usługach: RELAY (polling) albo DEBEZIUM (CDC). "
                        + "Zmiana działa od razu, bez restartu.");
    }
}
