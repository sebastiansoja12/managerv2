package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.platformadministration.application.port.primary.IntegrationDeadLetterPort;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.DeadLetterRecordMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * Collects the dead letter topics of every listener group in every service ({@code <topic>.<group>.dlt}) so the
 * platform owner can see and retry failed integration events.
 */
public class IntegrationDeadLetterListener {

    private final IntegrationDeadLetterPort integrationDeadLetterPort;

    private final DeadLetterRecordMapper mapper;

    public IntegrationDeadLetterListener(final IntegrationDeadLetterPort integrationDeadLetterPort,
                                         final DeadLetterRecordMapper mapper) {
        this.integrationDeadLetterPort = integrationDeadLetterPort;
        this.mapper = mapper;
    }

    @KafkaListener(
            id = "platform-dead-letter-collector",
            groupId = "platform-dead-letter-collector",
            topicPattern = ".*\\.dlt",
            properties = {"auto.offset.reset=earliest", "metadata.max.age.ms=30000"})
    public void collect(final ConsumerRecord<String, String> record) {
        integrationDeadLetterPort.collect(mapper.toCollected(record));
    }
}
