package com.warehouse.eventoutbox.configuration;

import java.util.function.Consumer;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.retrytopic.DeadLetterPublishingRecovererFactory;
import org.springframework.kafka.retrytopic.RetryTopicBeanNames;
import org.springframework.kafka.retrytopic.RetryTopicConfigurer;
import org.springframework.kafka.retrytopic.RetryTopicConfigurationSupport;
import org.springframework.kafka.retrytopic.RetryTopicSchedulerWrapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import com.warehouse.eventoutbox.consumption.IntegrationEventRetryTopics;

/**
 * Spring Kafka retry topic infrastructure for integration event listeners
 * ({@link com.warehouse.eventoutbox.consumption.IntegrationEventRetryTopics}).
 */
@Configuration
@EnableConfigurationProperties(IntegrationEventRetryProperties.class)
@ConditionalOnProperty(name = "manager.events.consumer.retry.enabled", havingValue = "true", matchIfMissing = true)
public class IntegrationEventRetryConfiguration extends RetryTopicConfigurationSupport {

    @Bean
    public RetryTopicSchedulerWrapper integrationEventRetryScheduler() {
        final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("integration-event-retry-");
        scheduler.initialize();
        return new RetryTopicSchedulerWrapper(scheduler);
    }

    @Bean
    public IntegrationEventRetryTopics integrationEventRetryTopics(
            @Qualifier(RetryTopicBeanNames.RETRY_TOPIC_CONFIGURER_BEAN_NAME) final RetryTopicConfigurer retryTopicConfigurer,
            final KafkaOperations<?, ?> kafkaOperations,
            final IntegrationEventRetryProperties properties,
            final ObjectProvider<IntegrationEventTopicProperties> topicProperties) {
        final IntegrationEventTopicProperties topics = topicProperties.getIfAvailable();
        return new IntegrationEventRetryTopics(retryTopicConfigurer, kafkaOperations, properties,
                topics == null ? 1 : topics.replicationFactor());
    }

    /** Retry and dead letter topics may have fewer partitions than the source; Kafka partitions by key instead. */
    @Override
    protected Consumer<DeadLetterPublishingRecovererFactory> configureDeadLetterPublishingContainerFactory() {
        return factory -> factory.setPartitionResolver((record, topic) -> null);
    }
}
