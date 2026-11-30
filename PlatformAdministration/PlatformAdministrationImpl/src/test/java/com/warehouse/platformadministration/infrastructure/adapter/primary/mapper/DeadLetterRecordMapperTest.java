package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class DeadLetterRecordMapperTest {

    private final DeadLetterRecordMapper mapper = new DeadLetterRecordMapper();

    @Test
    void shouldReadOriginalTopicGroupErrorAndAttemptsAndDropBookkeepingHeaders() {
        final ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "shipment.events.delivery.dlt", 1, 42L, "SH-1", "{\"shipmentId\":1}");
        add(record, "ce_type", "shipment.status.changed");
        add(record, "traceparent", "00-a-b-01");
        add(record, "kafka_dlt-original-topic", "shipment.events");
        add(record, "kafka_dlt-original-topic", "shipment.events.delivery.retry-0");
        add(record, "kafka_dlt-original-consumer-group", "delivery");
        add(record, "kafka_dlt-exception-fqcn", "org.springframework.kafka.listener.ListenerExecutionFailedException");
        add(record, "kafka_dlt-exception-cause-fqcn", "java.lang.IllegalStateException");
        add(record, "kafka_dlt-exception-message", "database down");
        record.headers().add("retry_topic-attempts", ByteBuffer.allocate(Integer.BYTES).putInt(4).array());

        final CollectedDeadLetter collected = mapper.toCollected(record);

        assertThat(collected.source().topic()).isEqualTo("shipment.events.delivery.dlt");
        assertThat(collected.source().offset()).isEqualTo(42L);
        assertThat(collected.originalTopic()).isEqualTo("shipment.events");
        assertThat(collected.consumerGroup()).isEqualTo("delivery");
        assertThat(collected.eventType()).isEqualTo("shipment.status.changed");
        assertThat(collected.errorClass()).isEqualTo("java.lang.IllegalStateException");
        assertThat(collected.errorMessage()).isEqualTo("database down");
        assertThat(collected.attempts()).isEqualTo(4);
        assertThat(collected.headers()).containsOnlyKeys("ce_type", "traceparent");
    }

    @Test
    void shouldDeriveGroupFromTopicNameWhenHeaderIsMissing() {
        final ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "shipment.events.returning-read-model.dlt", 0, 0L, null, "{}");
        add(record, "kafka_dlt-original-topic", "shipment.events");

        assertThat(mapper.toCollected(record).consumerGroup()).isEqualTo("returning-read-model");
    }

    private static void add(final ConsumerRecord<String, String> record, final String name, final String value) {
        record.headers().add(name, value.getBytes(StandardCharsets.UTF_8));
    }
}
