package com.warehouse.tools.returntoken;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "returntoken")
public class ReturnTokenProperties {

    private String url;

    private String endpoint;

    public String getUrl() {
        return url;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }
}