package com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary;

import java.util.concurrent.TimeoutException;

import org.apache.kafka.common.errors.RetriableException;

import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxSendFailureClassifier;

public class KafkaOutboxSendFailureClassifier implements OutboxSendFailureClassifier {

    private static final int MAX_CAUSE_DEPTH = 16;

    @Override
    public boolean isTransient(final Throwable failure) {
        Throwable current = failure;
        for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
            if (current instanceof RetriableException || current instanceof TimeoutException) {
                return true;
            }
            current = current.getCause() == current ? null : current.getCause();
        }
        return false;
    }
}
