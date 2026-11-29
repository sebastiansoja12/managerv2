package com.warehouse.eventoutbox.configuration;

import java.util.Map;
import java.util.TreeMap;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.system.SystemVariableTopics;

@Configuration
@EnableConfigurationProperties(IntegrationEventTopicProperties.class)
public class IntegrationEventTopicConfiguration {

    @Bean
    @ConditionalOnProperty(name = "manager.events.topics.provision", havingValue = "true")
    public KafkaAdmin.NewTopics integrationEventTopics(
            final IntegrationEventRegistry integrationEventRegistry,
            final IntegrationEventTopicProperties properties,
            @Value("${manager.kafka.consumer.dlt-suffix:.DLT}") final String deadLetterSuffix,
            @Value("${manager.events.outbox.dead-letter-topic:outbox.dead}") final String outboxDeadLetterTopic) {
        final Map<String, Integer> partitionsByTopic = new TreeMap<>();
        integrationEventRegistry.definitions().stream()
                // declared compacted with one partition by SystemVariableConfiguration
                .filter(definition -> !SystemVariableTopics.SYSTEM_VARIABLES.equals(definition.topic()))
                .forEach(definition -> {
                    final int partitions = properties.partitionsOf(definition.topic());
                    partitionsByTopic.put(definition.topic(), partitions);
                    partitionsByTopic.put(definition.topic() + deadLetterSuffix, partitions);
                });
        partitionsByTopic.putIfAbsent(outboxDeadLetterTopic, properties.partitionsOf(outboxDeadLetterTopic));
        return new KafkaAdmin.NewTopics(partitionsByTopic.entrySet().stream()
                .map(topic -> TopicBuilder.name(topic.getKey())
                        .partitions(topic.getValue())
                        .replicas(properties.replicationFactor())
                        .build())
                .toArray(NewTopic[]::new));
    }
}
