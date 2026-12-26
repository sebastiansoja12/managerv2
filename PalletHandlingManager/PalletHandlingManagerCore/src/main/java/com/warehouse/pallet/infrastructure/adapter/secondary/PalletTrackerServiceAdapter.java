package com.warehouse.pallet.infrastructure.adapter.secondary;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.kafka.core.KafkaTemplate;

import com.warehouse.pallet.domain.model.PalletHistoryEntry;
import com.warehouse.pallet.domain.port.secondary.PalletTrackerServicePort;
import com.warehouse.pallet.infrastructure.adapter.secondary.mapper.PalletTrackerRequestMapper;

import tools.jackson.databind.json.JsonMapper;

public class PalletTrackerServiceAdapter implements PalletTrackerServicePort {

    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<Object, Object> kafkaTemplate;

    private final JsonMapper jsonMapper;

    private final PalletTrackerRequestMapper requestMapper;

    private final String topic;

    public PalletTrackerServiceAdapter(final KafkaTemplate<Object, Object> kafkaTemplate,
                                       final JsonMapper jsonMapper,
                                       final PalletTrackerRequestMapper requestMapper,
                                       final String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.requestMapper = requestMapper;
        this.topic = topic;
    }

    @Override
    public void publish(final PalletHistoryEntry entry) {
        final String message = this.jsonMapper.writeValueAsString(this.requestMapper.map(entry));
        try {
            this.kafkaTemplate.send(this.topic, entry.palletId().value(), message)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing pallet event " + entry.eventId().value(),
                    exception);
        } catch (final ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("Could not publish pallet event " + entry.eventId().value(), exception);
        }
    }
}
