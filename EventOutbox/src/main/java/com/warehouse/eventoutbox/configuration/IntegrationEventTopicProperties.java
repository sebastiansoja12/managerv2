package com.warehouse.eventoutbox.configuration;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("manager.events.topics")
public record IntegrationEventTopicProperties(@DefaultValue("false") boolean provision,
                                              @DefaultValue("1") int defaultPartitions,
                                              @DefaultValue("1") short replicationFactor,
                                              Map<String, Integer> partitions) {

    public IntegrationEventTopicProperties {
        requirePositive(defaultPartitions, "manager.events.topics.default-partitions");
        requirePositive(replicationFactor, "manager.events.topics.replication-factor");
        partitions = partitions == null ? Map.of() : Map.copyOf(partitions);
        partitions.forEach((topic, count) -> requirePositive(count, "manager.events.topics.partitions[" + topic + "]"));
    }

    public int partitionsOf(final String topic) {
        return this.partitions.getOrDefault(topic, this.defaultPartitions);
    }

    private static void requirePositive(final int value, final String property) {
        if (value <= 0) {
            throw new IllegalArgumentException(property + " must be positive");
        }
    }
}
