package com.warehouse.tools.supplier;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "supplier")
public class SupplierValidatorProperties {
    private String url;

    public void setUrl(String url) {
        this.url = url;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    private String endpoint;

    public String getUrl() {
        return url;
    }

    public String getEndpoint() {
        return endpoint;
    }
}
