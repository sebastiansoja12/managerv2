package com.warehouse.eventoutbox.system;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class SystemVariableReplicationListenerTest {

    private static final SystemVariableKey KEY = new SystemVariableKey("outbox.publisher");

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final SystemVariables systemVariables = new SystemVariables(null);
    private final SystemVariableReplicationListener listener =
            new SystemVariableReplicationListener(this.systemVariables, this.jsonMapper);

    @Test
    void shouldApplyLatestValueFromRelayLegacyEnvelope() {
        this.listener.onRecord(record(0, "{\"key\":{\"value\":\"outbox.publisher\"},\"value\":\"DEBEZIUM\","
                + "\"eventId\":\"1\",\"eventType\":\"platform.system-variable.changed\",\"version\":1}"));
        this.listener.onRecord(record(1, this.jsonMapper.writeValueAsString(
                new SystemVariableChangedIntegrationEvent(KEY, "RELAY"))));

        assertThat(this.systemVariables.value(KEY)).contains("RELAY");
    }

    @Test
    void shouldSkipUnreadableAndTombstoneRecords() {
        this.listener.onRecord(record(0, "not json"));
        this.listener.onRecord(record(1, null));

        assertThat(this.systemVariables.value(KEY)).isEmpty();
    }

    private static ConsumerRecord<String, String> record(final long offset, final String value) {
        return new ConsumerRecord<>(SystemVariableTopics.SYSTEM_VARIABLES, 0, offset, "outbox.publisher", value);
    }
}
