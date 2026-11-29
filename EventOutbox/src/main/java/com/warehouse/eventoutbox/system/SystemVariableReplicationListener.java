package com.warehouse.eventoutbox.system;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.PartitionOffset;
import org.springframework.kafka.annotation.TopicPartition;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class SystemVariableReplicationListener {

    private static final Logger log = LoggerFactory.getLogger(SystemVariableReplicationListener.class);

    private final SystemVariables systemVariables;
    private final ObjectMapper objectMapper;

    public SystemVariableReplicationListener(final SystemVariables systemVariables, final ObjectMapper objectMapper) {
        this.systemVariables = systemVariables;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            id = "system-variable-replication",
            groupId = "${spring.application.name:service}-system-variables",
            topicPartitions = @TopicPartition(topic = SystemVariableTopics.SYSTEM_VARIABLES,
                    partitionOffsets = @PartitionOffset(partition = "0", initialOffset = "0")),
            properties = "enable.auto.commit=false")
    public void onRecord(final ConsumerRecord<String, String> record) {
        if (record.value() == null) {
            return;
        }
        try {
            final SystemVariableChangedIntegrationEvent event =
                    this.objectMapper.readValue(record.value(), SystemVariableChangedIntegrationEvent.class);
            this.systemVariables.apply(event.key(), event.value());
        } catch (final JacksonException | IllegalArgumentException exception) {
            log.warn("[system-variables] skipped unreadable record at offset {}: {}", record.offset(),
                    exception.getMessage());
        }
    }
}
