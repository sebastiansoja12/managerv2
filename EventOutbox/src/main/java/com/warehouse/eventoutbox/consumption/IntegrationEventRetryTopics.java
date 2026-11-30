package com.warehouse.eventoutbox.consumption;

import org.springframework.kafka.config.KafkaListenerEndpointRegistrar;
import org.springframework.kafka.config.MethodKafkaListenerEndpoint;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.retrytopic.RetryTopicConfiguration;
import org.springframework.kafka.retrytopic.RetryTopicConfigurationBuilder;
import org.springframework.kafka.retrytopic.RetryTopicConfigurer;
import org.springframework.kafka.retrytopic.SameIntervalTopicReuseStrategy;

import com.warehouse.eventoutbox.configuration.IntegrationEventRetryProperties;
import com.warehouse.eventoutbox.integration.exception.NonRetryableIntegrationEventException;

/**
 * Registers a listener group's main endpoint together with its retry and dead letter endpoints.
 * Topics are scoped by group ({@code <topic>.<group>.retry-<index>}, {@code <topic>.<group>.dlt}) so a retry
 * in one group is never redelivered to the other groups listening to the same topic.
 */
public class IntegrationEventRetryTopics {

    public static final String DEFAULT_CONTAINER_FACTORY = "kafkaListenerContainerFactory";

    private final RetryTopicConfigurer retryTopicConfigurer;
    private final KafkaOperations<?, ?> kafkaOperations;
    private final IntegrationEventRetryProperties properties;
    private final short replicationFactor;

    public IntegrationEventRetryTopics(final RetryTopicConfigurer retryTopicConfigurer,
                                       final KafkaOperations<?, ?> kafkaOperations,
                                       final IntegrationEventRetryProperties properties,
                                       final short replicationFactor) {
        this.retryTopicConfigurer = retryTopicConfigurer;
        this.kafkaOperations = kafkaOperations;
        this.properties = properties;
        this.replicationFactor = replicationFactor;
    }

    public static String retryTopicSuffix(final String group) {
        return "." + group + ".retry";
    }

    public static String deadLetterTopicSuffix(final String group) {
        return "." + group + ".dlt";
    }

    public static String firstRetryTopic(final String topic, final String group) {
        return topic + retryTopicSuffix(group) + "-0";
    }

    public void register(final MethodKafkaListenerEndpoint<?, ?> mainEndpoint,
                         final RetryTopicConfigurer.EndpointProcessor endpointProcessor,
                         final KafkaListenerEndpointRegistrar registrar,
                         final String group,
                         final int partitions) {
        this.retryTopicConfigurer.processMainAndRetryListeners(endpointProcessor, mainEndpoint,
                configuration(group, partitions), registrar, null, DEFAULT_CONTAINER_FACTORY);
    }

    RetryTopicConfiguration configuration(final String group, final int partitions) {
        final RetryTopicConfigurationBuilder builder = RetryTopicConfigurationBuilder.newInstance()
                .maxAttempts(this.properties.maxAttempts());
        if (this.properties.multiplier() > 1) {
            builder.exponentialBackoff(this.properties.initialDelay().toMillis(), this.properties.multiplier(),
                    this.properties.maxDelay().toMillis());
        } else {
            builder.fixedBackOff(this.properties.initialDelay().toMillis());
        }
        return builder
                .retryTopicSuffix(retryTopicSuffix(group))
                .dltSuffix(deadLetterTopicSuffix(group))
                .suffixTopicsWithIndexValues()
                .sameIntervalTopicReuseStrategy(SameIntervalTopicReuseStrategy.MULTIPLE_TOPICS)
                .autoCreateTopicsWith(partitions, this.replicationFactor)
                .notRetryOn(NonRetryableIntegrationEventException.class)
                .create(this.kafkaOperations);
    }
}
