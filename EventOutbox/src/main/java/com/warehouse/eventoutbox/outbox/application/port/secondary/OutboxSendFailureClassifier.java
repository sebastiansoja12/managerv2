package com.warehouse.eventoutbox.outbox.application.port.secondary;

public interface OutboxSendFailureClassifier {

    boolean isTransient(final Throwable failure);
}
