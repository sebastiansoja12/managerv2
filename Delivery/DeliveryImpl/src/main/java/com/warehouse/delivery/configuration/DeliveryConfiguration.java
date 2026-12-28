package com.warehouse.delivery.configuration;

import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.infrastructure.adapter.DeliveryApiService;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryApiServiceAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryConfiguration {

    @Bean
    public DeliveryPort deliveryPort() {
        return new DeliveryPortImpl();
    }

    @Bean
    public DeliveryApiService deliveryApiService(final DeliveryPort deliveryPort) {
        return new DeliveryApiServiceAdapter(deliveryPort);
    }
}
