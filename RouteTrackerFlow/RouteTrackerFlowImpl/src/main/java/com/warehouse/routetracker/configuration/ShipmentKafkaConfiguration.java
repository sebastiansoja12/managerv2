package com.warehouse.routetracker.configuration;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.util.backoff.FixedBackOff;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class ShipmentKafkaConfiguration {

    private static final int ANY_PARTITION = -1;

    @Bean
    @Primary
    public RecordMessageConverter shipmentKafkaRecordMessageConverter(final JsonMapper jsonMapper) {
        return new StringJacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public DeadLetterPublishingRecoverer shipmentKafkaDeadLetterRecoverer(
            final KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${spring.kafka.consumer.group-id:route-tracker-flow}") final String groupId) {
        return new DeadLetterPublishingRecoverer(kafkaTemplate, (failedRecord, exception) ->
                new TopicPartition(failedRecord.topic() + "." + groupId + ".dlt", ANY_PARTITION));
    }

    @Bean
    public DefaultErrorHandler shipmentKafkaErrorHandler(
            final DeadLetterPublishingRecoverer shipmentKafkaDeadLetterRecoverer,
            @Value("${manager.kafka.consumer.retry.max-attempts:3}") final long maxAttempts,
            @Value("${manager.kafka.consumer.retry.backoff-ms:1000}") final long backoffMs) {
        return new DefaultErrorHandler(shipmentKafkaDeadLetterRecoverer,
                new FixedBackOff(backoffMs, Math.max(0, maxAttempts - 1)));
    }
}
