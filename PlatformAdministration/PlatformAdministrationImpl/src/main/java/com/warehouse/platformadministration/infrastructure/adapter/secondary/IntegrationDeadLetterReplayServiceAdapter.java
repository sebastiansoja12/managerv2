package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.eventoutbox.consumption.IntegrationEventRetryTopics;
import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterReplayServicePort;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class IntegrationDeadLetterReplayServiceAdapter implements IntegrationDeadLetterReplayServicePort {

    private static final Duration SEND_TIMEOUT = Duration.ofSeconds(10);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public IntegrationDeadLetterReplayServiceAdapter(final KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void replay(final IntegrationDeadLetter deadLetter) {
        final ProducerRecord<String, String> record = new ProducerRecord<>(
                IntegrationEventRetryTopics.firstRetryTopic(deadLetter.getOriginalTopic(), deadLetter.getConsumerGroup()),
                deadLetter.getMessageKey(), deadLetter.getPayload());
        deadLetter.getHeaders().forEach((name, value) ->
                record.headers().add(name, value.getBytes(StandardCharsets.UTF_8)));
        try {
            kafkaTemplate.send(record).get(SEND_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while replaying dead letter " + deadLetter.getId().value(),
                    exception);
        } catch (final ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("Could not replay dead letter " + deadLetter.getId().value(), exception);
        }
    }
}
