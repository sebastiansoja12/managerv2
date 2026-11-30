package com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;

import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.NotEnoughReplicasException;
import org.apache.kafka.common.errors.RecordTooLargeException;
import org.apache.kafka.common.errors.SerializationException;
import org.junit.jupiter.api.Test;

class KafkaOutboxSendFailureClassifierTest {

    private final KafkaOutboxSendFailureClassifier classifier = new KafkaOutboxSendFailureClassifier();

    @Test
    void shouldTreatRetriableBrokerErrorsAsTransient() {
        assertThat(this.classifier.isTransient(new NotEnoughReplicasException("min.insync.replicas"))).isTrue();
        assertThat(this.classifier.isTransient(
                new org.apache.kafka.common.errors.TimeoutException("metadata"))).isTrue();
    }

    @Test
    void shouldFindTransientCauseWrappedByProducerAndFuture() {
        assertThat(this.classifier.isTransient(new CompletionException(
                new KafkaException("send failed", new NotEnoughReplicasException("replicas"))))).isTrue();
        assertThat(this.classifier.isTransient(new TimeoutException())).isTrue();
    }

    @Test
    void shouldTreatBrokenRecordsAsPermanent() {
        assertThat(this.classifier.isTransient(new RecordTooLargeException("too large"))).isFalse();
        assertThat(this.classifier.isTransient(new SerializationException("bad payload"))).isFalse();
        assertThat(this.classifier.isTransient(new IllegalStateException("unexpected"))).isFalse();
    }
}
