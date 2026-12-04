package com.warehouse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;

@EnableConfigurationProperties
@EnableCaching
@EnableScheduling
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {"com.warehouse.security", "com.warehouse.returntoken",
        "com.warehouse.deliverytoken"})
@EntityScan(basePackages = {"com.warehouse.returntoken", "com.warehouse.deliverytoken", "com.warehouse.eventoutbox.outbox"})
@EnableJpaRepositories(basePackages = {"com.warehouse.returntoken", "com.warehouse.deliverytoken",
        "com.warehouse.eventoutbox.outbox"})
@Import(EventOutboxConfiguration.class)
@ConfigurationPropertiesScan(basePackages = {"com.warehouse.security", "com.warehouse.returntoken",
        "com.warehouse.deliverytoken"})
public class DeliveryProtectionApplication {

    public static void main(final String[] args) {
        SpringApplication.run(DeliveryProtectionApplication.class, args);
    }

}
