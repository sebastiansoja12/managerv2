package com.warehouse.returning.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shipment")
public class ShipmentProperties {

    private String url;

    private String name;

    private String endpoint;

    public String getUrl() {
        return url;
    }

    public String getName() {
        return name;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }
}