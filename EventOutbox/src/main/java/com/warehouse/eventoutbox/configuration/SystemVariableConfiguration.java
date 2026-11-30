package com.warehouse.eventoutbox.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.warehouse.eventoutbox.system.SystemVariableReplicationListener;
import com.warehouse.eventoutbox.system.SystemVariableTopics;
import com.warehouse.eventoutbox.system.SystemVariables;

import tools.jackson.databind.ObjectMapper;

@Configuration
public class SystemVariableConfiguration {

    @Bean
    public SystemVariables systemVariables(final ApplicationEventPublisher eventPublisher) {
        return new SystemVariables(eventPublisher);
    }

    @Bean
    public NewTopic systemVariablesTopic(final ObjectProvider<IntegrationEventTopicProperties> topicProperties) {
        final IntegrationEventTopicProperties topics = topicProperties.getIfAvailable();
        return TopicBuilder.name(SystemVariableTopics.SYSTEM_VARIABLES)
                .partitions(1)
                .replicas(topics == null ? 1 : topics.replicationFactor())
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_COMPACT)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "manager.events.system-variables.replication.enabled", havingValue = "true",
            matchIfMissing = true)
    public SystemVariableReplicationListener systemVariableReplicationListener(final SystemVariables systemVariables,
                                                                               final ObjectMapper objectMapper) {
        return new SystemVariableReplicationListener(systemVariables, objectMapper);
    }
}
