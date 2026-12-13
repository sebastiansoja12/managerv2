package com.warehouse.deliveryprotection.configuration;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.support.converter.RecordMessageConverter;

import com.warehouse.eventoutbox.consumption.IntegrationEventMessageConverter;
import com.warehouse.eventoutbox.consumption.IntegrationEventTypeResolver;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class DeliveryProtectionKafkaConfiguration {

    @Bean
    @Primary
    public RecordMessageConverter deliveryProtectionKafkaRecordMessageConverter(
            final JsonMapper jsonMapper,
            final ObjectProvider<IntegrationEventRegistry> integrationEventRegistry) {
        return new IntegrationEventMessageConverter(jsonMapper,
                new IntegrationEventTypeResolver(integrationEventRegistry::getIfAvailable));
    }
}
