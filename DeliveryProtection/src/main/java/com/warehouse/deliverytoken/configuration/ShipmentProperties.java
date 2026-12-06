package com.warehouse.deliverytoken.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shipment")
public record ShipmentProperties(String url, String name) {
}
