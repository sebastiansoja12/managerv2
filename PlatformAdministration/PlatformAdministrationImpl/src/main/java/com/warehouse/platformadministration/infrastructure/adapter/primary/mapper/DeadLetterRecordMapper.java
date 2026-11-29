package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.eventoutbox.kafka.KafkaEventHeaders;
import com.warehouse.platformadministration.domain.vo.CollectedDeadLetter;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.retrytopic.RetryTopicHeaders;
import org.springframework.kafka.support.KafkaHeaders;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Reads a record from a listener group's dead letter topic. Kafka and retry bookkeeping headers are dropped from the
 * stored headers, so a replay looks like the original event.
 */
public class DeadLetterRecordMapper {

    public static final String DEAD_LETTER_TOPIC_SUFFIX = ".dlt";

    private static final String KAFKA_PREFIX = "kafka_";

    private static final String RETRY_PREFIX = "retry_topic-";

    public CollectedDeadLetter toCollected(final ConsumerRecord<String, String> record) {
        final String originalTopic = first(record, KafkaHeaders.DLT_ORIGINAL_TOPIC).orElse(record.topic());
        final String consumerGroup = first(record, KafkaHeaders.DLT_ORIGINAL_CONSUMER_GROUP)
                .orElseGet(() -> groupFromTopicName(record.topic(), originalTopic));
        return new CollectedDeadLetter(
                new DeadLetterSource(record.topic(), record.partition(), record.offset()),
                originalTopic,
                consumerGroup,
                last(record, KafkaEventHeaders.CE_TYPE).or(() -> last(record, KafkaEventHeaders.EVENT_TYPE)).orElse(null),
                record.key(),
                record.value(),
                eventHeaders(record),
                last(record, KafkaHeaders.DLT_EXCEPTION_CAUSE_FQCN).or(() -> last(record, KafkaHeaders.DLT_EXCEPTION_FQCN))
                        .orElse(null),
                last(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE).orElse(null),
                attempts(record),
                Instant.ofEpochMilli(record.timestamp()));
    }

    private static Map<String, String> eventHeaders(final ConsumerRecord<String, String> record) {
        final Map<String, String> headers = new LinkedHashMap<>();
        record.headers().forEach(header -> {
            if (!header.key().startsWith(KAFKA_PREFIX) && !header.key().startsWith(RETRY_PREFIX)
                    && header.value() != null) {
                headers.put(header.key(), new String(header.value(), StandardCharsets.UTF_8));
            }
        });
        return headers;
    }

    private static int attempts(final ConsumerRecord<String, String> record) {
        final Header header = record.headers().lastHeader(RetryTopicHeaders.DEFAULT_HEADER_ATTEMPTS);
        if (header == null || header.value() == null) {
            return 1;
        }
        return header.value().length == Integer.BYTES
                ? ByteBuffer.wrap(header.value()).getInt()
                : Integer.parseInt(new String(header.value(), StandardCharsets.UTF_8));
    }

    private static String groupFromTopicName(final String deadLetterTopic, final String originalTopic) {
        final String withoutSuffix = deadLetterTopic.endsWith(DEAD_LETTER_TOPIC_SUFFIX)
                ? deadLetterTopic.substring(0, deadLetterTopic.length() - DEAD_LETTER_TOPIC_SUFFIX.length())
                : deadLetterTopic;
        return withoutSuffix.startsWith(originalTopic + ".")
                ? withoutSuffix.substring(originalTopic.length() + 1)
                : withoutSuffix;
    }

    private static Optional<String> first(final ConsumerRecord<String, String> record, final String name) {
        return StreamSupport.stream(record.headers().headers(name).spliterator(), false)
                .findFirst()
                .map(DeadLetterRecordMapper::text);
    }

    private static Optional<String> last(final ConsumerRecord<String, String> record, final String name) {
        return Optional.ofNullable(record.headers().lastHeader(name)).map(DeadLetterRecordMapper::text);
    }

    private static String text(final Header header) {
        return header.value() == null ? null : new String(header.value(), StandardCharsets.UTF_8);
    }
}
