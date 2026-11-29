package com.warehouse.tools.parcelstatus;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "parcel")
public class ShipmentStatusProperties {
    private String url;
    private String endpoint;
    private Long port;

    public String getUrl() {
        return url;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public Long getPort() {
        return port;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public void setPort(final Long port) {
        this.port = port;
    }
}
